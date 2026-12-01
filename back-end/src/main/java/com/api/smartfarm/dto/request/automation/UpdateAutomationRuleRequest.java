package com.api.smartfarm.dto.request.automation;

import com.api.smartfarm.enums.RecoveryCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateAutomationRuleRequest {

    @NotBlank(message = "Threshold ID is required")
    private String thresholdId;

    @NotBlank(message = "Actuator device ID is required")
    private String actuatorDeviceId;

    @NotNull(message = "belowMinOn is required")
    private Boolean belowMinOn;

    @NotNull(message = "aboveMaxOn is required")
    private Boolean aboveMaxOn;

    private BigDecimal recoveryValue;

    private RecoveryCondition recoveryCondition;

    @NotNull(message = "enabled is required")
    private Boolean enabled;
}
