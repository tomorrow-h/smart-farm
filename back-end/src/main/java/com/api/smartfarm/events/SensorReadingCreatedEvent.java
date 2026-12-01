package com.api.smartfarm.events;

import com.api.smartfarm.enums.Parameter;

import java.math.BigDecimal;

public record SensorReadingCreatedEvent(
        String sensorReadingId,
        String deviceId,
        String gardenId,
        Parameter parameter,
        BigDecimal value,
        String unit,
        java.time.LocalDateTime recordedAt
) {
}
