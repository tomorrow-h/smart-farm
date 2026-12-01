package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeviceStatus {
    ONLINE("Online"),
    OFFLINE("Offline"),
    ERROR("Error"),
    INACTIVE("Inactive");

    private final String value;
}
