package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ActivityType {
    DATA_RECEIVED("Data Received"),
    THRESHOLD_EXCEEDED("Threshold Exceeded"),
    ALERT_CREATED("Alert Created"),
    DEVICE_CONTROL("Device Control"),
    DEVICE_STATUS_CHANGED("Device Status Change");

    private final String value;
}
