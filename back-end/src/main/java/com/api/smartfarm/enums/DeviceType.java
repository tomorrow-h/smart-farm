package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeviceType {
    SENSOR("Sensor"),
    ACTUATOR("Actuator");

    private final String value;
}
