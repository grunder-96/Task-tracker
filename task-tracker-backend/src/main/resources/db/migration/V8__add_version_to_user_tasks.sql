ALTER TABLE user_tasks ADD version INT;

UPDATE user_tasks SET version = 0 WHERE version IS NULL;

ALTER TABLE user_tasks ALTER COLUMN version SET NOT NULL;

ALTER TABLE user_tasks ALTER COLUMN version SET DEFAULT 0;