package com.api.smartfarm.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank(message = "app.jwt.secret (JWT_SECRET) must not be blank")
        @Size(min = 32, message = "app.jwt.secret (JWT_SECRET) must be at least 32 characters")
        String secret,

        @Min(value = 1000, message = "app.jwt.expiration must be at least 1000 milliseconds")
        long expiration,

        @Min(value = 1, message = "app.jwt.refresh-token-expiration-days must be at least 1 day")
        int refreshTokenExpirationDays
) {}