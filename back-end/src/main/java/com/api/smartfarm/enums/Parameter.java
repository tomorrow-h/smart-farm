package com.api.smartfarm.enums;

import com.api.smartfarm.exceptions.AppException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Parameter {

    TEMPERATURE("Temperature", "°C"),
    HUMIDITY("Humidity", "%"),
    SOIL_MOISTURE("Soil Moisture", "%"),
    LIGHT("Light", "lx");

    private final String value;
    private final String unit;

    public static Parameter fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new AppException(ErrorCode.INIT_NULL_VALUE);
        }

        String normalizedValue = value.trim();

        for (Parameter parameter : values()) {
            if (parameter.name().equalsIgnoreCase(normalizedValue)
                    || parameter.getValue().equalsIgnoreCase(normalizedValue)) {
                return parameter;
            }
        }

        throw new AppException(ErrorCode.INVALID_PARAMETER, value);
    }
}