-- ============================================================
-- V1: Create Smart Farm database schema
-- ============================================================

-- ============================================================
-- 1. ROLE
-- ============================================================
CREATE TABLE roles (
    id VARCHAR(20) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uk_roles_name UNIQUE (name)
);


-- ============================================================
-- 2. USER
-- ============================================================
CREATE TABLE users (
    id VARCHAR(20) NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(60) NOT NULL,
    full_name VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(10),
    is_active BOOLEAN NOT NULL,
    role_id VARCHAR(20) NOT NULL,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email),

    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
);


-- ============================================================
-- 3. GARDEN
-- ============================================================
CREATE TABLE gardens (
    id VARCHAR(20) NOT NULL,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(10) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_gardens PRIMARY KEY (id),
    CONSTRAINT uk_gardens_code UNIQUE (code)
);


-- ============================================================
-- 4. DEVICE
-- ============================================================
CREATE TABLE devices (
    id VARCHAR(20) NOT NULL,
    garden_id VARCHAR(20),
    device_code VARCHAR(10) NOT NULL,
    name VARCHAR(255) NOT NULL,
    device_type VARCHAR(50) NOT NULL,
    device_model VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    description TEXT,

    registered_at TIMESTAMP NOT NULL,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_devices PRIMARY KEY (id),
    CONSTRAINT uk_devices_device_code UNIQUE (device_code),

    CONSTRAINT fk_devices_garden
        FOREIGN KEY (garden_id)
        REFERENCES gardens(id)
);


-- ============================================================
-- 5. THRESHOLD
-- ============================================================
CREATE TABLE thresholds (
    id VARCHAR(20) NOT NULL,
    device_id VARCHAR(20) NOT NULL,
    parameter VARCHAR(50) NOT NULL,
    min_value NUMERIC(10, 2) NOT NULL,
    max_value NUMERIC(10, 2) NOT NULL,
    is_active BOOLEAN NOT NULL,
    created_by VARCHAR(20) NOT NULL,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_thresholds PRIMARY KEY (id),

    CONSTRAINT fk_thresholds_device
        FOREIGN KEY (device_id)
        REFERENCES devices(id),

    CONSTRAINT fk_thresholds_created_by
        FOREIGN KEY (created_by)
        REFERENCES users(id)
);


-- ============================================================
-- 6. SENSOR READING
-- ============================================================
CREATE TABLE sensor_readings (
    id VARCHAR(20) NOT NULL,
    device_id VARCHAR(20) NOT NULL,
    parameter VARCHAR(50) NOT NULL,
    value NUMERIC(10, 2) NOT NULL,
    unit VARCHAR(50),

    recorded_at TIMESTAMP NOT NULL,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_sensor_readings PRIMARY KEY (id),

    CONSTRAINT fk_sensor_readings_device
        FOREIGN KEY (device_id)
        REFERENCES devices(id)
);


-- ============================================================
-- 7. ALERT
-- ============================================================
CREATE TABLE alerts (
    id VARCHAR(20) NOT NULL,
    device_id VARCHAR(20) NOT NULL,
    threshold_id VARCHAR(20) NOT NULL,
    parameter VARCHAR(50) NOT NULL,
    value NUMERIC(10, 2) NOT NULL,
    threshold_value NUMERIC(10, 2),
    alert_type VARCHAR(50) NOT NULL,
    message TEXT,
    alert_status VARCHAR(50) NOT NULL,

    triggered_at TIMESTAMP NOT NULL,
    acknowledged_at TIMESTAMP,
    resolved_at TIMESTAMP,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_alerts PRIMARY KEY (id),

    CONSTRAINT fk_alerts_device
        FOREIGN KEY (device_id)
        REFERENCES devices(id),

    CONSTRAINT fk_alerts_threshold
        FOREIGN KEY (threshold_id)
        REFERENCES thresholds(id)
);


-- ============================================================
-- 8. ACTIVITY LOG
-- ============================================================
CREATE TABLE activity_logs (
    id VARCHAR(20) NOT NULL,
    user_id VARCHAR(20) NOT NULL,
    device_id VARCHAR(20) NOT NULL,
    activity_type VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    description TEXT,
    metadata TEXT,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_activity_logs PRIMARY KEY (id),

    CONSTRAINT fk_activity_logs_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_activity_logs_device
        FOREIGN KEY (device_id)
        REFERENCES devices(id)
);

CREATE TABLE refresh_tokens (
    id VARCHAR(20) NOT NULL,
    user_id VARCHAR(20) NOT NULL,
    expired_time TIMESTAMP,
    is_revoked BOOLEAN NOT NULL,
    refresh_token VARCHAR(60) NOT NULL,
    revoked_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_refresh_tokens
        PRIMARY KEY (id),

    CONSTRAINT uk_refresh_tokens_user
        UNIQUE (user_id),

    CONSTRAINT uk_refresh_tokens_token
        UNIQUE (refresh_token),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);