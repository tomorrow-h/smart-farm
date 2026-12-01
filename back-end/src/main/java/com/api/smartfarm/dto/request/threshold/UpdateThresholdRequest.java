package com.api.smartfarm.dto.request.threshold;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateThresholdRequest {

    @NotNull(message = "Minimum value is required")
    private BigDecimal minValue;

    @NotNull(message = "Maximum value is required")
    private BigDecimal maxValue;
}