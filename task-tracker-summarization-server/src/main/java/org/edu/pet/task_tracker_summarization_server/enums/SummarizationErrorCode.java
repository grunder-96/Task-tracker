package org.edu.pet.task_tracker_summarization_server.enums;

public enum SummarizationErrorCode {

    INVALID_REQUEST,
    LLM_AUTH_FAILED,
    LLM_CLIENT_ERROR,
    LLM_SERVER_ERROR,
    LLM_UNAVAILABLE,
    REPORT_STORAGE_UNAVAILABLE,
    UNEXPECTED
}