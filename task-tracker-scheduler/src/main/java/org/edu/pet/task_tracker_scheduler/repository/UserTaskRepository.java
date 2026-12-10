package org.edu.pet.task_tracker_scheduler.repository;

import org.edu.pet.task_tracker_scheduler.model.ReportPeriod;
import org.edu.pet.task_tracker_scheduler.model.User;
import org.edu.pet.task_tracker_scheduler.model.UserTask;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class UserTaskRepository {

    private static final String FIND_TASKS_FOR_USER_QUERY = """
            SELECT t.created_at, t.done_at, t.title, t.done from user_tasks t
            WHERE t.user_id = :userId AND ((t.done_at >= :start AND t.done_at < :end) OR t.done_at IS NULL)
            """;

    private static final String FIND_TASKS_FOR_REPORT_QUERY = """
            SELECT u.id, u.email, t.created_at, t.done_at, t.title, t.done from users u
            JOIN user_tasks t ON t.user_id = u.id
            WHERE (t.done_at >= :start AND t.done_at < :end) OR t.done_at IS NULL
            """;

    private final JdbcClient jdbcClient;

    public Map<User, List<UserTask>> findTasksForReport(ReportPeriod reportPeriod) {

        return jdbcClient.sql(FIND_TASKS_FOR_REPORT_QUERY)
            .param("start", TimeStamps.toUtc(reportPeriod.start()))
            .param("end", TimeStamps.toUtc(reportPeriod.end()))
            .query(rs -> {

                Map<User, List<UserTask>> map = new HashMap<>();

                while (rs.next()) {

                    User user = new User(rs.getLong("id"), rs.getString("email"));

                    Instant createdAt = TimeStamps.readInstant(rs, "created_at");
                    Instant doneAt = TimeStamps.readInstant(rs, "done_at");

                    UserTask userTask = new UserTask(createdAt, doneAt,
                        rs.getString("title"), rs.getBoolean("done"));

                    map.computeIfAbsent(user, key -> new ArrayList<>())
                        .add(userTask);
                }

                return map;
            });
    }

    public List<UserTask> findTasksForUser(Long userId, ReportPeriod reportPeriod) {

        return jdbcClient.sql(FIND_TASKS_FOR_USER_QUERY)
            .param("userId", userId)
            .param("start", TimeStamps.toUtc(reportPeriod.start()))
            .param("end", TimeStamps.toUtc(reportPeriod.end()))
            .query((rs, rowNumber) -> new UserTask(
                TimeStamps.readInstant(rs, "created_at"),
                TimeStamps.readInstant(rs, "done_at"),
                rs.getString("title"),
                rs.getBoolean("done")))
            .list();
    }

    UserTaskRepository(@Qualifier("userTasksJdbcClient") JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }
}