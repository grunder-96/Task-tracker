package org.edu.pet.task_tracker_scheduler.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.edu.pet.task_tracker_scheduler.config.SchedulerProperties;
import org.edu.pet.task_tracker_scheduler.enums.ReportFailureCode;
import org.edu.pet.task_tracker_scheduler.model.FailedReport;
import org.edu.pet.task_tracker_scheduler.model.ReportPeriod;
import org.edu.pet.task_tracker_scheduler.model.User;
import org.edu.pet.task_tracker_scheduler.model.UserTask;
import org.edu.pet.task_tracker_scheduler.repository.ReportFailureRepository;
import org.edu.pet.task_tracker_scheduler.repository.UserRepository;
import org.edu.pet.task_tracker_scheduler.repository.UserTaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportRetryService {

    private final UserRepository userRepository;
    private final UserTaskRepository userTaskRepository;
    private final ReportFailureRepository  reportFailureRepository;

    private final ReportOrchestratorService reportOrchestratorService;
    private final SchedulerProperties schedulerProperties;

    public void retrySending() {

        List<FailedReport> reports = reportFailureRepository.findRetryable(
                schedulerProperties.retryAttempts(), schedulerProperties.retryAttempts());

        if (reports.isEmpty()) {
            return;
        }

        log.info("Retrying {} failed reports",  reports.size());

        for (FailedReport report : reports) {
            retryOne(report);
        }
    }

    private void retryOne(FailedReport report) {

        ReportPeriod reportPeriod = report.period();
        Long userId = report.userId();

        try {

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalStateException("User " + userId + " not found"));

            List<UserTask> tasks = userTaskRepository.findTasksForUser(userId, reportPeriod);

            if (reportOrchestratorService.sendUserReport(user, tasks, reportPeriod)) {

                reportFailureRepository.markResolved(userId, reportPeriod);
                log.info("Retry succeeded for user {}, period {}", userId, reportPeriod.key());
            } else {
                log.warn("Retry failed for user {}, period {}", userId, reportPeriod.key());
            }
        } catch (RuntimeException e) {

            log.warn("Retry failed for user {}, period {}: {}", userId, reportPeriod.key(), e.getMessage());
            UUID userUuid = ReportIds.buildEmailMessageId(userId, reportPeriod);
            reportFailureRepository.recordFailure(userId, reportPeriod, ReportFailureCode.UNEXPECTED, userUuid);
        }
    }
}