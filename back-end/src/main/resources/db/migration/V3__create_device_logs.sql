-- Device-generated events are separate from actions by authenticated users.
-- Do not relax the NOT NULL constraint on activity_logs.user_id.
CREATE TABLE device_logs (
    id VARCHAR(20) NOT NULL PRIMARY KEY,
    device_id VARCHAR(20) NOT NULL,
    sensor_reading_id VARCHAR(20),
    event_type VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_device_logs_device FOREIGN KEY (device_id) REFERENCES devices(id),
    CONSTRAINT fk_device_logs_sensor_reading FOREIGN KEY (sensor_reading_id) REFERENCES sensor_readings(id),
    CONSTRAINT uk_device_logs_sensor_reading UNIQUE (sensor_reading_id)
);

CREATE INDEX idx_device_logs_device_created ON device_logs (device_id, created_at DESC);
CREATE INDEX idx_device_logs_created ON device_logs (created_at DESC);
