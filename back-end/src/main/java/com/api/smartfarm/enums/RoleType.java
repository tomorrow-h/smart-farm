package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RoleType {
    ADMIN("Admin"),
    IOT("IOT"),
    FARMER("Farmer");

    private final String value;
}
