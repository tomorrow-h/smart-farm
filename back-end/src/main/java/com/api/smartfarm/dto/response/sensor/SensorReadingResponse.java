package com.api.smartfarm.dto.response.sensor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SensorReadingResponse {
    private String id;

    private String deviceId;

    private String deviceName;

    private String gardenId;

    private String gardenName;

    private String parameter;

    private BigDecimal value;

    private String unit;

    private LocalDateTime recordedAt;
}
