-- A device is online only after receiving a valid MQTT INPUT reading.
-- Existing devices remain OFFLINE until they send new telemetry.
ALTER TABLE devices ADD COLUMN last_seen_at TIMESTAMP;
CREATE INDEX idx_devices_presence ON devices (status, last_seen_at);
