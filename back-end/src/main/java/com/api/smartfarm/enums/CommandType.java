package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CommandType {
    POWER("Power"),
    SET_LEVEL("Set level"),
    SET_SPEED("Set speed"),
    SET_TARGET("Set target"),
    RESET("Reset");

    private final String value;
}
