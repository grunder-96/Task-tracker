package org.edu.pet.task_tracker_scheduler.service;

import lombok.extern.slf4j.Slf4j;
import org.edu.pet.task_tracker_scheduler.dto.SummarizationRequest;
import org.edu.pet.task_tracker_scheduler.dto.SummarizationResponse;
import org.edu.pet.task_tracker_scheduler.enums.ReportFailureCode;
import org.edu.pet.task_tracker_scheduler.exception.AbstractSchedulerException;
import org.edu.pet.task_tracker_scheduler.model.ReportPeriod;
import org.edu.pet.task_tracker_scheduler.model.User;
import org.edu.pet.task_tracker_scheduler.model.UserTask;
import org.edu.pet.task_tracker_scheduler.repository.ReportFailureRepository;
import org.edu.pet.task_tracker_scheduler.repository.UserTaskRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class ReportOrchestratorService {

    private final UserTaskRepository userTaskRepository;
    private final ReportFailureRepository reportFailureRepository;
    private final KafkaSummarizationReplyService summarizationService;
    private final KafkaEmailSendingService emailSendingService;
    private final ThreadPoolTaskExecutor executor;

    public void sendReports(ReportPeriod reportPeriod) {

        Map<User, List<UserTask>> tasksMap = userTaskRepository.findTasksForReport(reportPeriod);

        List<CompletableFuture<Boolean>> reportFutures = new ArrayList<>();

        for (Map.Entry<User, List<UserTask>> entry : tasksMap.entrySet()) {

            User user = entry.getKey();
            List<UserTask> tasks = entry.getValue();

            reportFutures.add(CompletableFuture.supplyAsync(() -> sendUserReport(user, tasks, reportPeriod), executor));
        }

        CompletableFuture.allOf(reportFutures.toArray(new CompletableFuture[0])).join();

        long sent = reportFutures.stream()
            .filter(CompletableFuture::join)
            .count();

        long skipped = tasksMap.size() - sent;

        log.info("Reports sending finished: sent={}, skipped={}", sent, skipped);
    }

    public boolean sendUserReport(User user, List<UserTask> tasks, ReportPeriod reportPeriod) {

        UUID requestId = ReportIds.buildSummarizationRequestId(user.id(), reportPeriod);

        try {

            SummarizationRequest summarizationRequest = new SummarizationRequest(requestId, tasks);
            SummarizationResponse summarizationResponse = summarizationService.getSummarizationReply(summarizationRequest);

            if (!summarizationResponse.success()) {

                handleFailure(user.id(), reportPeriod, summarizationResponse.errorCode(), requestId, "Summarization returned failure");
                return false;
            }

            emailSendingService.sendToKafka(ReportIds.buildEmailMessageId(user.id(), reportPeriod), user, summarizationResponse.report());
            return true;
        } catch (AbstractSchedulerException e) {

            handleFailure(user.id(), reportPeriod, e.getErrorCode(), requestId, e.getMessage());
            return false;
        }  catch (RuntimeException e) {

            handleFailure(user.id(), reportPeriod, ReportFailureCode.UNEXPECTED, requestId, e.getMessage());
            return false;
        }
    }

    private void handleFailure(Long userId, ReportPeriod reportPeriod,
                               ReportFailureCode errorCode, UUID requestId, String message) {

        if (errorCode.isRetryable()) {

            log.warn("Retryable failure for user {}: code={}, requestId={}, message={}", userId, errorCode, requestId, message);
            reportFailureRepository.recordFailure(userId, reportPeriod, errorCode, requestId);
        } else {
            log.error("Permanent failure for user {}: code={}, requestId={}, message={}", userId, errorCode, requestId, message);
        }
    }

    public ReportOrchestratorService(
            UserTaskRepository userTaskRepository,
            ReportFailureRepository reportFailureRepository,
            KafkaSummarizationReplyService summarizationService,
            KafkaEmailSendingService emailSendingService,
            @Qualifier("reportExecutor") ThreadPoolTaskExecutor executor) {

        this.userTaskRepository = userTaskRepository;
        this.reportFailureRepository = reportFailureRepository;
        this.summarizationService = summarizationService;
        this.emailSendingService = emailSendingService;
        this.executor = executor;
    }
}