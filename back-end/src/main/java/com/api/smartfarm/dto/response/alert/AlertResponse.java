package com.api.smartfarm.dto.response.alert;

import com.api.smartfarm.enums.AlertStatus;
import com.api.smartfarm.enums.AlertType;
import com.api.smartfarm.enums.Parameter;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AlertResponse {
    private String id;

    private String deviceId;
    private String deviceCode;
    private String deviceName;

    private String gardenId;
    private String gardenName;

    private String thresholdId;
    private Parameter parameter;

    private BigDecimal value;
    private BigDecimal thresholdValue;

    private AlertType alertType;
    private String message;
    private AlertStatus status;

    private LocalDateTime triggeredAt;
    private LocalDateTime lastViolatedAt;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private boolean thresholdSnapshot;
    private long violationCount;
    private boolean episodeManaged;
    private LocalDateTime endedAt;
    private String endReason;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
}
