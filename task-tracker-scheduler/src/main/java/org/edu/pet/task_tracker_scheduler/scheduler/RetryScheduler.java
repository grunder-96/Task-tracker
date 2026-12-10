package org.edu.pet.task_tracker_scheduler.scheduler;

import lombok.RequiredArgsConstructor;
import org.edu.pet.task_tracker_scheduler.service.ReportRetryService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RetryScheduler {

    private final ReportRetryService reportRetryService;

    @Scheduled(fixedDelayString = "${app.scheduler.retry-delay}")
    public void retry() {
        reportRetryService.retrySending();
    }
}