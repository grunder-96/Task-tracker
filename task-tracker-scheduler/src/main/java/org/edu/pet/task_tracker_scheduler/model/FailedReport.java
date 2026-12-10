package org.edu.pet.task_tracker_scheduler.model;

import java.time.Instant;

public record FailedReport(Long userId, Instant periodStart, Instant periodEnd) {

    public ReportPeriod period() {
        return new ReportPeriod(periodStart, periodEnd);
    }
}