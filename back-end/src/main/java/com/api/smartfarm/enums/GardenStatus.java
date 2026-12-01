package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GardenStatus {
    ACTIVE("Active"),
    MAINTENANCE("Maintenance"),
    CLOSED("closed");

    private final String value;
}
