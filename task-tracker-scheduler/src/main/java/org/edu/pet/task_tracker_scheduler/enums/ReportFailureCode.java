package org.edu.pet.task_tracker_scheduler.enums;

public enum ReportFailureCode {

    INVALID_REQUEST(false),
    LLM_AUTH_FAILED(false),
    LLM_CLIENT_ERROR(false),
    LLM_SERVER_ERROR(true),
    LLM_UNAVAILABLE(true),
    REPORT_STORAGE_UNAVAILABLE(true),
    UNEXPECTED(false),
    //specific
    SUMMARIZATION_TIMEOUT(true),
    EMAIL_SENDING_FAILED(true);

    private final boolean retryable;

    ReportFailureCode(boolean retryable) {
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}