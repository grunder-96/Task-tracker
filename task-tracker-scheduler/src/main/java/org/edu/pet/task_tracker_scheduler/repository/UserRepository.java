package org.edu.pet.task_tracker_scheduler.repository;

import org.edu.pet.task_tracker_scheduler.model.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository {

    private static final String FIND_BY_ID_QUERY = """
            SELECT id, email FROM users WHERE id = :userId
            """;

    private final JdbcClient jdbcClient;

    public Optional<User> findById(Long userId) {

        return jdbcClient.sql(FIND_BY_ID_QUERY)
            .param("userId", userId)
            .query((rs, rowNumber) -> new User(rs.getLong("id"), rs.getString("email")))
            .optional();
    }

    public UserRepository(@Qualifier("userTasksJdbcClient") JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }
}