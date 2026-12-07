CREATE TABLE IF NOT EXISTS processed_emails (
    message_id UUID PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);