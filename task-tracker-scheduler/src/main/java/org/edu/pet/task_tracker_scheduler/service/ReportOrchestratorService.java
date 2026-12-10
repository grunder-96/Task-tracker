package org.edu.pet.task_tracker_scheduler.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.edu.pet.task_tracker_scheduler.dto.SummarizationRequest;
import org.edu.pet.task_tracker_scheduler.dto.SummarizationResponse;
import org.edu.pet.task_tracker_scheduler.model.ReportPeriod;
import org.edu.pet.task_tracker_scheduler.model.User;
import org.edu.pet.task_tracker_scheduler.model.UserTask;
import org.edu.pet.task_tracker_scheduler.repository.ReportFailureRepository;
import org.edu.pet.task_tracker_scheduler.repository.UserTaskRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportOrchestratorService {

    private static final String MESSAGE_ID_PREFIX = "email-report";

    private final UserTaskRepository userTaskRepository;
    private final ReportFailureRepository reportFailureRepository;
    private final KafkaSummarizationReplyService summarizationService;
    private final KafkaEmailSendingService emailSendingService;

    public void sendReports(ReportPeriod reportPeriod) {

        Map<User, List<UserTask>> tasksMap = userTaskRepository.findTasksForReport(reportPeriod);

        int sent = 0;
        int skipped = 0;

        for (Map.Entry<User, List<UserTask>> entry : tasksMap.entrySet()) {

            User user = entry.getKey();
            List<UserTask> tasks = entry.getValue();

            if (sendUserReport(user, tasks, reportPeriod)) {
                sent++;
            } else {
                skipped++;
            }
        }

        log.info("Reports sending finished: sent={}, skipped={}", sent, skipped);
    }

    public boolean sendUserReport(User user, List<UserTask> tasks, ReportPeriod reportPeriod) {

        try {

            SummarizationRequest summarizationRequest = prepareSummarizationRequest(user.id(), reportPeriod, tasks);
            SummarizationResponse summarizationResponse = summarizationService.getSummarizationReply(summarizationRequest);

            if (!summarizationResponse.success()) {

                log.warn("Summarization failed for user {}: {}", user.id(), summarizationResponse.errorMessage());
                reportFailureRepository.recordFailure(user.id(), reportPeriod, summarizationResponse.errorMessage());
                return false;
            }

            emailSendingService.sendToKafka(buildEmailMessageId(user.id(), reportPeriod), user, summarizationResponse.report());
            return true;
        } catch (RuntimeException e) {

            log.warn("Report skipped for user {}: {}", user.id(), e.getMessage());
            reportFailureRepository.recordFailure(user.id(), reportPeriod, e.getMessage());
            return false;
        }
    }

    private UUID buildNameUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    private UUID buildSummarizationRequestId(Long userId, ReportPeriod reportPeriod) {
        return buildNameUuid(userId + ":" + reportPeriod.key());
    }

    private UUID buildEmailMessageId(Long userId, ReportPeriod reportPeriod) {
        return buildNameUuid(MESSAGE_ID_PREFIX + ":" + userId + ":" + reportPeriod.key());
    }

    private SummarizationRequest prepareSummarizationRequest(Long userId, ReportPeriod reportPeriod, List<UserTask> tasks) {

        UUID requestId = buildSummarizationRequestId(userId, reportPeriod);
        return new SummarizationRequest(requestId, tasks);
    }
}