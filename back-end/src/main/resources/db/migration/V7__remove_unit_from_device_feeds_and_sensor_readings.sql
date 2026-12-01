
-- Remove unit columns from device_feeds and sensor_readings.

ALTER TABLE device_feeds
    DROP COLUMN IF EXISTS unit;

ALTER TABLE sensor_readings
    DROP COLUMN IF EXISTS unit;