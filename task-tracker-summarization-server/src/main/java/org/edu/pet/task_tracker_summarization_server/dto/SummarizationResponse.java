package org.edu.pet.task_tracker_summarization_server.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import org.edu.pet.task_tracker_summarization_server.enums.SummarizationErrorCode;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SummarizationResponse {

    private final boolean success;
    private final String report;
    private final SummarizationErrorCode errorCode;

    public static SummarizationResponse success(String report) {
        return new SummarizationResponse(true, report, null);
    }

    public static SummarizationResponse failed(SummarizationErrorCode summarizationErrorCode) {
        return new SummarizationResponse(false, null, summarizationErrorCode);
    }

    @JsonCreator
    private SummarizationResponse(boolean success, String report, SummarizationErrorCode errorCode) {
        this.success = success;
        this.report = report;
        this.errorCode = errorCode;
    }
}