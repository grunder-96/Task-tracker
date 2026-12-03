package org.edu.pet.task_tracker_summarization_server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record TaskItem(

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        Instant createdAt,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        Instant doneAt,

        String title,

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        boolean done) {

}