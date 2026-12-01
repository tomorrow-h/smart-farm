package com.api.smartfarm.entities;

import com.api.smartfarm.enums.DeviceState;
import com.api.smartfarm.enums.DeviceStatus;
import com.api.smartfarm.enums.DeviceType;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Entity(name = "devices")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Device extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "garden_id")
    private Garden garden;

    @Column(name = "device_code", unique = true, nullable = false, columnDefinition = "VARCHAR(10)")
    private String deviceCode;

    @Column(nullable = false, columnDefinition = "VARCHAR(255)")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = false, length = 50)
    private DeviceType deviceType;

    @Column(name = "device_model", nullable = true, columnDefinition = "VARCHAR(255)")
    private String deviceModel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private DeviceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceState state;

    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "registered_at", nullable = false, updatable = false)
    private LocalDateTime registeredAt;

    @OneToMany(mappedBy = "device")
    private Set<DeviceFeed> feeds;

    @OneToMany(mappedBy = "device")
    private Set<Threshold> thresholds;

    @OneToMany(mappedBy = "device")
    private Set<Alert> alerts;

    @OneToMany(mappedBy = "device")
    private Set<ActivityLog> activityLogs;

    @OneToMany(mappedBy = "device")
    private Set<SensorReading> sensorReadings;
}