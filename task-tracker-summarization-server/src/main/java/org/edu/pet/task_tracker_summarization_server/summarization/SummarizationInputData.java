package org.edu.pet.task_tracker_summarization_server.summarization;

import org.edu.pet.task_tracker_summarization_server.dto.TaskItem;

import java.util.List;

public record SummarizationInputData(int doneCountBeforeLimit,
                                     int pendingCountBeforeLimit,
                                     int doneTasksCount,
                                     int pendingTasksCount,
                                     List<TaskItem> doneTasks,
                                     List<TaskItem> pendingTasks) {

}