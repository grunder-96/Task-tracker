package org.edu.pet.task_tracker_backend.scheduling;

import org.edu.pet.task_tracker_backend.dto.EmailMessage;

import java.util.UUID;

public final class WelcomeEmailMessageFactory {

    private static final String SUBJECT = "Welcome to TaskTracker!";

    private static final String BODY = """
            You have successfully registered in TaskTracker.
            You can now create tasks and track their progress.
            """;

    public static EmailMessage create(UUID messageId, String email) {
        return new EmailMessage(messageId, email, SUBJECT, BODY);
    }
}