package com.api.smartfarm.entities;

import com.api.smartfarm.enums.Parameter;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Set;

@Entity(name = "thresholds")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Threshold extends BaseEntity {

    @Column(name = "last_alert_reading_at")
    private java.time.LocalDateTime lastAlertReadingAt;
    @Column(name = "last_alert_reading_id", length = 20)
    private String lastAlertReadingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "device_id")
    private Device device;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Parameter parameter;

    @Column(name = "min_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal minValue;

    @Column(name = "max_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal maxValue;

    @Column(nullable = false, name = "is_active")
    private boolean isActive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "created_by")
    private User user;

    @OneToMany(mappedBy = "threshold")
    private Set<Alert> alerts;
}
