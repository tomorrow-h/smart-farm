package com.api.smartfarm.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity(name = "device_schedule_states")
@Getter @Setter
public class DeviceScheduleState extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false, unique = true)
    private Device device;

    @Column(name = "last_command_on", nullable = false)
    private boolean lastCommandOn;

    @Column(name = "last_command_at")
    private LocalDateTime lastCommandAt;
    
    @Column(name = "last_error", length = 1000)
    private String lastError;
}
