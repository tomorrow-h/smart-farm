package com.api.smartfarm.dto.response.devicelog;

import com.api.smartfarm.entities.DeviceLog;
import java.time.LocalDateTime;

public record DeviceLogResponse(
        String id,
        String deviceId,
        String sensorReadingId,
        String eventType,
        String action,
        String description,
        LocalDateTime createdAt
) {
    public static DeviceLogResponse from(DeviceLog log) {
        return new DeviceLogResponse(log.getId(), log.getDeviceId(),
                log.getSensorReadingId(), log.getEventType(),
                log.getAction(), log.getDescription(), log.getCreatedAt());
    }
}