package com.api.smartfarm.dto.request.sensor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorReadingRequest {
    @NotBlank
    private String deviceId;

    @NotBlank
    private String parameter;

    @NotNull
    private BigDecimal value;
}
