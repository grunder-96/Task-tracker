package org.edu.pet.task_tracker_scheduler.repository;

import lombok.RequiredArgsConstructor;
import org.edu.pet.task_tracker_scheduler.enums.ReportFailureCode;
import org.edu.pet.task_tracker_scheduler.model.FailedReport;
import org.edu.pet.task_tracker_scheduler.model.ReportPeriod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class
ReportFailureRepository {

    private static final String RECORD_FAILURE_QUERY = """
            INSERT INTO report_failures(user_id, period_start, period_end, reason, request_id)
            VALUES (:userId, :start, :end, :reason, :requestId)
            ON CONFLICT (user_id, period_start, period_end)
            DO UPDATE SET reason = EXCLUDED.reason,
                attempts = report_failures.attempts + 1,
                last_attempt_at = now(),
                resolved = false
            """;

    private static final String FIND_RETRYABLE_QUERY = """
            SELECT user_id, period_start, period_end, request_id
            FROM report_failures
            WHERE NOT resolved AND attempts < :maxAttempts
            ORDER BY last_attempt_at
            LIMIT :batchSize
            """;

    private static final String MARK_RESOLVED_QUERY = """
            UPDATE report_failures
            SET resolved = true, last_attempt_at = now()
            WHERE user_id = :userId AND period_start = :start AND period_end = :end
            """;

    private final JdbcClient jdbcClient;

    public void recordFailure(Long userId, ReportPeriod reportPeriod, ReportFailureCode code, UUID requestId) {

        jdbcClient.sql(RECORD_FAILURE_QUERY)
            .param("userId", userId)
            .param("start", TimeStamps.toUtc(reportPeriod.start()))
            .param("end", TimeStamps.toUtc(reportPeriod.end()))
            .param("reason", code.name())
            .param("requestId", requestId)
            .update();
    }

    public List<FailedReport> findRetryable(int maxAttempts, int batchSize) {

        return jdbcClient.sql(FIND_RETRYABLE_QUERY)
            .param("maxAttempts", maxAttempts)
            .param("batchSize", batchSize)
            .query((rs, rowNumber) -> new FailedReport(
                    rs.getLong("user_id"),
                    TimeStamps.readInstant(rs, "period_start"),
                    TimeStamps.readInstant(rs, "period_end")))
            .list();
    }

    public void markResolved(Long userId, ReportPeriod period) {

        jdbcClient.sql(MARK_RESOLVED_QUERY)
            .param("userId", userId)
            .param("start", TimeStamps.toUtc(period.start()))
            .param("end", TimeStamps.toUtc(period.end()))
            .update();
    }
}