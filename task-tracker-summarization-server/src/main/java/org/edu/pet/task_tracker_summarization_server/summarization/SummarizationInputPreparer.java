package org.edu.pet.task_tracker_summarization_server.summarization;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.edu.pet.task_tracker_summarization_server.dto.TaskItem;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SummarizationInputPreparer {

    private static final int MAX_LATEST_TASKS_BY_STATUS = 10;

    private static final Comparator<TaskItem> BY_CREATED_DESC = Comparator.comparing(
        TaskItem::createdAt, Comparator.reverseOrder());

    private static final Comparator<TaskItem> BY_COMPLETED_DESC = Comparator.comparing(
        TaskItem::doneAt, Comparator.reverseOrder());

    public SummarizationInputData prepare(List<TaskItem> tasks) {

        if  (tasks == null || tasks.isEmpty()) {
            return new SummarizationInputData(0, 0 , 0, 0, List.of(), List.of());
        }

        Map<Boolean, List<TaskItem>> byStatus = tasks.stream()
            .collect(Collectors.partitioningBy(TaskItem::done));

        List<TaskItem> doneTasks = sortAndLimit(byStatus.get(true), BY_COMPLETED_DESC);
        List<TaskItem> pendingTasks = sortAndLimit(byStatus.get(false), BY_CREATED_DESC);

        return new SummarizationInputData(
                byStatus.get(true).size(),
                byStatus.get(false).size(),
                doneTasks.size(),
                pendingTasks.size(),
                doneTasks,
                pendingTasks);
    }

    private List<TaskItem> sortAndLimit(List<TaskItem> tasks, Comparator<TaskItem> comparator) {

        return tasks.stream()
                .sorted(comparator)
                .limit(MAX_LATEST_TASKS_BY_STATUS)
                .toList();
    }
}