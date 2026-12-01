CREATE TABLE device_schedules (
    id VARCHAR(20) PRIMARY KEY,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    device_id VARCHAR(20) NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    is_enable BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_schedule_time CHECK (start_time <> end_time)
);
-- ISO weekdays: Monday=1 through Sunday=7. Days refer to the start of a run.
CREATE TABLE device_schedule_days (
    schedule_id VARCHAR(20) NOT NULL REFERENCES device_schedules(id) ON DELETE CASCADE,
    day_of_week INTEGER NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    PRIMARY KEY (schedule_id, day_of_week)
);
CREATE INDEX idx_device_schedules_device ON device_schedules(device_id);

-- Durable command state survives restarts and disabling/deleting the last schedule.
CREATE TABLE device_schedule_states (
    id VARCHAR(20) PRIMARY KEY,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    device_id VARCHAR(20) NOT NULL UNIQUE REFERENCES devices(id) ON DELETE CASCADE,
    last_command_on BOOLEAN NOT NULL DEFAULT FALSE,
    last_command_at TIMESTAMP,
    last_error VARCHAR(1000)
);
