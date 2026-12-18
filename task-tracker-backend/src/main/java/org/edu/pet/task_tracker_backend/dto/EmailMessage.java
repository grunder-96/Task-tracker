package org.edu.pet.task_tracker_backend.dto;

import java.util.UUID;

public record EmailMessage(UUID messageId, String to, String subject, String body) {

}