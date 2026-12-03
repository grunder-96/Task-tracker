package org.edu.pet.task_tracker_scheduler.model;

import java.time.Instant;

public record UserTask(Instant createdAt,
                       Instant doneAt,
                       String title,
                       boolean done) {

}