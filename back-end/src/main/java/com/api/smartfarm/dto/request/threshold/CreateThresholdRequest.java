package com.api.smartfarm.dto.request.threshold;

import com.api.smartfarm.enums.Parameter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateThresholdRequest {

    @NotBlank(message = "Device ID is required")
    private String deviceId;

    @NotNull(message = "Parameter is required")
    private Parameter parameter;

    @NotNull(message = "Minimum value is required")
    private BigDecimal minValue;

    @NotNull(message = "Maximum value is required")
    private BigDecimal maxValue;
}