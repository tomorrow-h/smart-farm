package com.api.smartfarm.dto.response.alert;

import java.time.LocalDateTime;

public record DeviceAlertGroupResponse(String deviceId, String deviceName, String deviceCode,
        String gardenName, long alertCount, long activeCount, long openCount,
        LocalDateTime latestAt, AlertResponse latestAlert) {}
