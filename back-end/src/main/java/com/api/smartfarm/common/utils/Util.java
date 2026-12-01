package com.api.smartfarm.common.utils;

import com.api.smartfarm.common.constants.Constant;
import com.api.smartfarm.common.constants.MessageConstant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.security.SecureRandom;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Util {
    private static final String ALPHANUMERIC = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static String getPrefix(Class<?> className) {
        String prefix = Constant.PREFIX_ENTITIES.get(className);
        if (prefix == null) {
            throw new IllegalArgumentException(MessageConstant.ERROR_NOT_FOUND_PREFIX_ENTITY);
        }
        return prefix;
    }

    public static String randomAlphaNumber(int length) {
        return SECURE_RANDOM.ints(length, 0, ALPHANUMERIC.length())
                .mapToObj(ALPHANUMERIC::charAt)
                .map(Object::toString)
                .collect(Collectors.joining());
    }
}