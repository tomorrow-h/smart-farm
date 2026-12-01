ALTER TABLE alerts
    ADD COLUMN last_violated_at TIMESTAMP,
    ADD COLUMN min_value NUMERIC(10,2),
    ADD COLUMN max_value NUMERIC(10,2),
    ADD COLUMN violation_count BIGINT NOT NULL DEFAULT 1,
    ADD COLUMN episode_managed BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN ended_at TIMESTAMP,
    ADD COLUMN end_reason VARCHAR(30);
UPDATE alerts SET last_violated_at = triggered_at;
ALTER TABLE alerts ALTER COLUMN last_violated_at SET NOT NULL;
-- Preserve historical records; coalesce only new managed episodes.
CREATE UNIQUE INDEX uq_alert_open_episode ON alerts(threshold_id, parameter)
    WHERE episode_managed = TRUE AND ended_at IS NULL;
CREATE INDEX idx_alert_device_last_violation ON alerts(device_id, last_violated_at DESC);
ALTER TABLE thresholds
    ADD COLUMN last_alert_reading_at TIMESTAMP,
    ADD COLUMN last_alert_reading_id VARCHAR(20);
