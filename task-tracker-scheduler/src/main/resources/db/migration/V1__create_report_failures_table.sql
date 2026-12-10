CREATE TABLE IF NOT EXISTS report_failures (
    user_id BIGINT NOT NULL,
    period_start TIMESTAMPTZ NOT NULL,
    period_end TIMESTAMPTZ NOT NULL,
    reason TEXT,
    attempts INT NOT NULL DEFAULT 1,
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    last_attempt_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, period_start, period_end)
);

CREATE INDEX report_failures_unresolved_idx on report_failures(last_attempt_at) WHERE NOT resolved;