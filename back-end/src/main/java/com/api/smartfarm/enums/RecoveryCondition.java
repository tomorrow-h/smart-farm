package com.api.smartfarm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RecoveryCondition {
    ABOVE_OR_EQUAL("Above Or Equal"),
    BELOW_OR_EQUAL("Bellow Or Equal");

    private final String value;
}