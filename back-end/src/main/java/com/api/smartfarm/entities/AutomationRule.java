package com.api.smartfarm.entities;

import com.api.smartfarm.enums.RecoveryCondition;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity(name = "automation_rules")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomationRule extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "threshold_id", nullable = false)
    private Threshold threshold;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actuator_device_id", nullable = false)
    private Device actuatorDevice;

    @Column(name = "below_min_on", nullable = false)
    private boolean belowMinOn;

    @Column(name = "above_max_on", nullable = false)
    private boolean aboveMaxOn;

    @Column(name = "recovery_value", precision = 10, scale = 2)
    private BigDecimal recoveryValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "recovery_condition", nullable = false)
    private RecoveryCondition recoveryCondition;

    @Column(name = "is_enabled", nullable = false)
    private boolean enabled;

    @Column(name = "last_command", length = 10)
    private String lastCommand;
}