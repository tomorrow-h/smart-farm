package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AlertType {
    ABOVE_MAX("Above Max"),
    BELOW_MIN("Below Min");

    private final String value;
}
