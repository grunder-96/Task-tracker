package org.edu.pet.task_tracker_summarization_server.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record SummarizationRequest(

        @NotNull
        UUID requestId,

        @NotNull
        List<TaskItem> tasks) {

}