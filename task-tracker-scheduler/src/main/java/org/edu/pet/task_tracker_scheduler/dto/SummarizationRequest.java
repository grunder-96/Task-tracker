package org.edu.pet.task_tracker_scheduler.dto;

import org.edu.pet.task_tracker_scheduler.model.UserTask;

import java.util.List;
import java.util.UUID;

public record SummarizationRequest(UUID requestId, List<UserTask> tasks) {

}