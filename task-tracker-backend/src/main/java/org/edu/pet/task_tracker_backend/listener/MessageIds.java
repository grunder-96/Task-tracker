package org.edu.pet.task_tracker_backend.listener;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class MessageIds {

    private static final String WELCOME_MESSAGE_ID_PREFIX = "welcome";

    public static UUID buildWelcomeMessageId(Long userId) {
        return buildNameUuid(WELCOME_MESSAGE_ID_PREFIX + ":" + userId);
    }

    private static UUID buildNameUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    private MessageIds() {

    }
}