package org.edu.pet.task_tracker_email_sender.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ProcessedEmailRepository {

    private static final String INSERT_IF_ABSENT_QUERY = """
            INSERT INTO processed_emails(message_id) VALUES (:messageId) ON CONFLICT DO NOTHING
            """;

    private final JdbcClient jdbcClient;

    public boolean insertIfAbsent(UUID messageId) {

        int inserted = jdbcClient.sql(INSERT_IF_ABSENT_QUERY)
            .param("messageId", messageId)
            .update();

        return inserted == 1;
    }
}