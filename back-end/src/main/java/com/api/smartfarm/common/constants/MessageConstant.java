package com.api.smartfarm.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageConstant {

    public static final String ERROR_NOT_FOUND_PREFIX_ENTITY = "Not found prefix entity";

    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String LOGOUT_SUCCESS = "Logout successful";
    public static final String REGISTER_SUCCESS = "Registration successful.";
    public static final String TOKEN_REFRESH_SUCCESS = "Token refreshed successfully";
    public static final String REFRESH_TOKEN_NOT_FOUND = "Refresh token [{}] does not exist";
    public static final String REFRESH_TOKEN_IS_REVOKED = "Refresh token [{}] is revoked";
    public static final String REFRESH_TOKEN_IS_EXPIRED = "Refresh token [{}] is expired";

    public static final String SENSOR_READING_CREATED_SUCCESS = "Sensor data has been saved";
    public static final String RETRIEVED_DATA_SUCCESS = "Data is retrieved";
    public static final String PAGE_MIN = "Page index must be zero or greater.";
    public static final String PAGE_SIZE_MAX = "Page size must not exceed 100.";
    public static final String KEY_WORD_TOO_LONG = "Keyword is too long";
    public static final String SENSOR_READING_RETRIEVED_SUCCESS = "Sensor data retrieved successfully";
    public static final String LATEST_SENSOR_READING_RETRIEVED_SUCCESS = "Latest sensor readings retrieved successfully";
    public static final String LATEST_SENSOR_GARDEN_RETRIEVED_SUCCESS = "Latest sensor readings by garden retrieved successfully";
}
