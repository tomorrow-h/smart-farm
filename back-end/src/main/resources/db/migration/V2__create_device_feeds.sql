-- Feed-to-device mapping; every device can expose multiple telemetry or command feeds.
-- Configure group keys to match the Adafruit IO groups created in your account.
CREATE TABLE device_feeds (
    id VARCHAR(20) PRIMARY KEY,
    device_id VARCHAR(20) NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    adafruit_group_key VARCHAR(100) NOT NULL,
    adafruit_feed_key VARCHAR(100) NOT NULL,
    parameter VARCHAR(50) NOT NULL,
    direction VARCHAR(10) NOT NULL CHECK (direction IN ('INPUT', 'OUTPUT')),
    unit VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_device_feeds_group_feed UNIQUE (adafruit_group_key, adafruit_feed_key)
);
CREATE INDEX idx_device_feeds_device ON device_feeds(device_id);
