package com.api.smartfarm.dto.response.automation;

import com.api.smartfarm.enums.Parameter;
import com.api.smartfarm.enums.RecoveryCondition;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AutomationRuleResponse {

    private String id;

    private String thresholdId;
    private String sensorDeviceId;
    private String sensorDeviceName;
    private Parameter parameter;
    private BigDecimal minValue;
    private BigDecimal maxValue;

    private String actuatorDeviceId;
    private String actuatorDeviceName;

    private boolean belowMinOn;
    private boolean aboveMaxOn;
    private BigDecimal recoveryValue;
    private RecoveryCondition recoveryCondition;
    private boolean enabled;
    private String lastCommand;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
