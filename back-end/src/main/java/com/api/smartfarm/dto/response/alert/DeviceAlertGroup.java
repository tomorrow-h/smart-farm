package com.api.smartfarm.dto.response.alert;

import java.time.LocalDateTime;

public interface DeviceAlertGroup {
    String getDeviceId();
    String getDeviceName();
    String getDeviceCode();
    String getGardenName();
    long getAlertCount();
    long getActiveCount();
    long getOpenCount();
    LocalDateTime getLatestAt();
}
