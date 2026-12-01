package com.api.smartfarm.entities;

import com.api.smartfarm.enums.AlertStatus;
import com.api.smartfarm.enums.AlertType;
import com.api.smartfarm.enums.Parameter;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity(name = "alerts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alert extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "device_id")
    private Device device;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "threshold_id")
    private Threshold threshold;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Parameter parameter;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal value;

    @Column(name = "threshold_value", nullable = true, precision = 10, scale = 2)
    private BigDecimal thresholdValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type", nullable = false, length = 50)
    private AlertType alertType;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "alert_status", nullable = false, length = 50)
    private AlertStatus status;

    @Column(name = "triggered_at", nullable = false, updatable = false)
    private LocalDateTime triggeredAt;

    @Column(name = "last_violated_at", nullable = false)
    private LocalDateTime lastViolatedAt;
    @Column(name = "min_value", precision = 10, scale = 2)
    private BigDecimal minValue;
    @Column(name = "max_value", precision = 10, scale = 2)
    private BigDecimal maxValue;
    @Builder.Default
    @Column(name = "violation_count", nullable = false)
    private long violationCount = 1;
    @Column(name = "episode_managed", nullable = false)
    private boolean episodeManaged;
    @Column(name = "ended_at")
    private LocalDateTime endedAt;
    @Column(name = "end_reason", length = 30)
    private String endReason;

    @PrePersist
    private void initializeEpisodeTime() {
        if (lastViolatedAt == null) lastViolatedAt = triggeredAt;
    }

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
}
