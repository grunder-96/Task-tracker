package org.edu.pet.task_tracker_scheduler.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public record ReportPeriod(Instant start, Instant end) {

    public ReportPeriod {

        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Report period start must be before end");
        }
    }

    public static ReportPeriod ofDay(LocalDate date, ZoneId zone) {

        ZonedDateTime start = date.atStartOfDay(zone);
        Instant startInstant = start.toInstant();
        Instant endInstant = start.plusDays(1).toInstant();
        return new ReportPeriod(startInstant, endInstant);
    }

    public String key() {
        return start + ":" + end;
    }
}