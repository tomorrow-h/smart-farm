package com.api.smartfarm.config.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(
        @NotBlank(message = "app.cors.allowed-origins (ALLOWED_ORIGINS) must not be blank")
        String allowedOrigins
) {}
