package com.api.smartfarm.services;

import com.api.smartfarm.dto.response.alert.AlertResponse;
import com.api.smartfarm.dto.response.alert.DeviceAlertGroupResponse;
import com.api.smartfarm.entities.Alert;
import com.api.smartfarm.entities.Threshold;
import com.api.smartfarm.enums.AlertStatus;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Map;

public interface AlertService {
    Alert create(Alert alert);
    Alert evaluateThresholdReading(SensorReadingCreatedEvent event);
    Page<DeviceAlertGroupResponse> getDeviceGroups(AlertStatus status, Pageable pageable);
    Page<AlertResponse> getAlerts(
            String deviceId,
            AlertStatus status,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );
    AlertResponse getAlertById(String alertId);
    AlertResponse updateAlertStatus(
            String alertId,
            AlertStatus status
    );
    Map<String, Long> getAlertSummary();
}
