package org.edu.pet.task_tracker_scheduler.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.edu.pet.task_tracker_scheduler.config.SchedulerProperties;
import org.edu.pet.task_tracker_scheduler.model.ReportPeriod;
import org.edu.pet.task_tracker_scheduler.service.ReportOrchestratorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReportScheduler {

    private final SchedulerProperties schedulerProperties;
    private final ReportOrchestratorService orchestratorService;
    private final Clock clock;

    @Scheduled(cron = "${app.scheduler.cron}", zone = "${app.scheduler.zone}")
    public void run() {

        LocalDate reportDate = LocalDate.now(clock.withZone(schedulerProperties.zone())).minusDays(1);

        log.info("Report sending for {} started", reportDate);
        orchestratorService.sendReports(ReportPeriod.ofDay(reportDate, schedulerProperties.zone()));
    }
}