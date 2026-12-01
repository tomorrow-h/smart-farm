package com.api.smartfarm.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "device_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceLog extends BaseEntity {

    @Column(name = "device_id", nullable = false, length = 20)
    private String deviceId;

    @Column(name = "sensor_reading_id", length = 20, unique = true)
    private String sensorReadingId;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}
