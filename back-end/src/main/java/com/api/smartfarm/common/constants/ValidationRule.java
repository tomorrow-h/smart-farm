package com.api.smartfarm.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ValidationRule {

    public static final long MAX_FILE_SIZE_5MB = 5L * 1024 * 1024;

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Username {
        public static final String REGEX = "^[a-zA-Z0-9_]{3,50}$";
        public static final String MESSAGE = "Username must be 3–50 characters and can only contain letters, numbers and underscores.";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Email {
        public static final String REGEX = "^[a-zA-Z0-9._]+@[a-zA-Z0-9.]+\\.[a-zA-Z]{2,}$";
        public static final String MESSAGE = "Email cannot be empty and must be valid.";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Password {
        public static final String REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]{8,50}$";
        public static final String MESSAGE = "Password must be 8\u201350 chars with uppercase, lowercase, numbers and without special characters or Vietnamese letters.";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Phone {
        public static final String REGEX = "^\\d{4,20}$";
        public static final String MESSAGE = "Phone number must contain only digits and be 4\u201320 characters long.";
    }
}