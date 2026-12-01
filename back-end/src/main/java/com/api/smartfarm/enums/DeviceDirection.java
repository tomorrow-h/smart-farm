package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeviceDirection {
    INPUT("Input"),
    OUTPUT("Output");

    private final String value;
}
