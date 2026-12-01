CREATE TABLE automation_rules (
    id VARCHAR(20) NOT NULL,
    threshold_id VARCHAR(20) NOT NULL,
    actuator_device_id VARCHAR(20) NOT NULL,

    below_min_on BOOLEAN NOT NULL DEFAULT TRUE,
    above_max_on BOOLEAN NOT NULL DEFAULT FALSE,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,

    last_command VARCHAR(10),

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_automation_rules
        PRIMARY KEY (id),

    CONSTRAINT fk_automation_rules_threshold
        FOREIGN KEY (threshold_id)
        REFERENCES thresholds(id),

    CONSTRAINT fk_automation_rules_actuator
        FOREIGN KEY (actuator_device_id)
        REFERENCES devices(id),

    CONSTRAINT chk_automation_last_command
        CHECK (
            last_command IS NULL
            OR last_command IN ('ON', 'OFF')
        ),

    CONSTRAINT uk_automation_threshold_actuator
        UNIQUE (threshold_id, actuator_device_id)
);

CREATE INDEX idx_automation_rules_enabled
    ON automation_rules (is_enabled, threshold_id);