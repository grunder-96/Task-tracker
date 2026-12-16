package org.edu.pet.task_tracker_scheduler.service;

import org.edu.pet.task_tracker_scheduler.model.ReportPeriod;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class ReportIds {

    private static final String MESSAGE_ID_PREFIX = "email-report";

    public static UUID buildSummarizationRequestId(Long userId, ReportPeriod reportPeriod) {
        return buildNameUuid(userId + ":" + reportPeriod.key());
    }

    public static UUID buildEmailMessageId(Long userId, ReportPeriod reportPeriod) {
        return buildNameUuid(MESSAGE_ID_PREFIX + ":" + userId + ":" + reportPeriod.key());
    }

    private static UUID buildNameUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    private ReportIds() {

    }
}