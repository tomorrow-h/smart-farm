package com.api.smartfarm.dto.response.threshold;

import com.api.smartfarm.enums.Parameter;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ThresholdResponse {

    private String id;

    private String deviceId;
    private String deviceCode;
    private String deviceName;

    private Parameter parameter;
    private BigDecimal minValue;
    private BigDecimal maxValue;

    private boolean active;

    private String createdById;
    private String createdByUsername;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}