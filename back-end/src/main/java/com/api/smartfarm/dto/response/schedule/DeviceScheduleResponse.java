package com.api.smartfarm.dto.response.schedule;

import java.time.LocalDateTime;
import java.util.Set;

public record DeviceScheduleResponse(
        String id, String name, String deviceId, String deviceName,
        String startTime, String endTime, Set<Integer> daysOfWeek, boolean enabled,
        String timezone, boolean activeNow, Boolean lastCommandOn,
        LocalDateTime lastCommandAt, String lastError,
        LocalDateTime createdAt, LocalDateTime updatedAt
) {}
