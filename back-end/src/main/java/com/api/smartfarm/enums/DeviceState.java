package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeviceState {
    ON("On"),
    OFF("Off");

    private final String value;
}