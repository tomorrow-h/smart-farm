package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.response.alert.AlertResponse;
import com.api.smartfarm.dto.response.alert.DeviceAlertGroupResponse;
import com.api.smartfarm.common.constants.Constant;
import com.api.smartfarm.entities.Alert;
import com.api.smartfarm.entities.Threshold;
import com.api.smartfarm.enums.AlertStatus;
import com.api.smartfarm.enums.AlertType;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.events.AlertCreatedEvent;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.AlertRepository;
import com.api.smartfarm.repositories.ThresholdRepository;
import jakarta.persistence.EntityManager;
import com.api.smartfarm.services.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {
    private final ApplicationEventPublisher eventPublisher;
    private final AlertRepository alertRepository;
    private final ThresholdRepository thresholdRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public Alert create(Alert alert) {

        Alert saved = alertRepository.save(alert);

        eventPublisher.publishEvent(
                new AlertCreatedEvent(
                        saved.getId(),
                        saved.getDevice().getId(),
                        saved.getDevice().getGarden().getId(),
                        saved.getMessage()
                )
        );

        return saved;
    }

    @Override
    @Transactional
    public Alert evaluateThresholdReading(SensorReadingCreatedEvent event) {
        if (event == null || event.value() == null || event.parameter() == null) return null;
        // Lock the parent even when no alert exists, preventing concurrent inserts
        // from creating one episode per sample. The unique partial index backs this up.
        Threshold threshold = thresholdRepository.lockForAlertEvaluation(event.deviceId(), event.parameter()).orElse(null);
        if (threshold == null) return null;
        entityManager.refresh(threshold);
        LocalDateTime measuredAt = event.recordedAt() != null ? event.recordedAt() : LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM));
        if (java.util.Objects.equals(event.sensorReadingId(), threshold.getLastAlertReadingId()) ||
                (threshold.getLastAlertReadingAt() != null && measuredAt.isBefore(threshold.getLastAlertReadingAt()))) return null;
        threshold.setLastAlertReadingAt(measuredAt);
        threshold.setLastAlertReadingId(event.sensorReadingId());

        Alert open = alertRepository.findFirstByThreshold_IdAndParameterAndEpisodeManagedTrueAndEndedAtIsNull(threshold.getId(), event.parameter()).orElse(null);
        if (!threshold.isActive()) {
            if (open != null) closeEpisode(open, measuredAt, "THRESHOLD_DISABLED");
            return open;
        }
        if (open != null && (!sameNumber(open.getMinValue(), threshold.getMinValue()) || !sameNumber(open.getMaxValue(), threshold.getMaxValue()))) {
            closeEpisode(open, measuredAt, "THRESHOLD_CHANGED");
            open = null;
        }
        boolean belowMin = threshold.getMinValue() != null && event.value().compareTo(threshold.getMinValue()) < 0;
        boolean aboveMax = threshold.getMaxValue() != null && event.value().compareTo(threshold.getMaxValue()) > 0;
        if (!belowMin && !aboveMax) {
            if (open != null) closeEpisode(open, measuredAt, "NORMAL");
            return open;
        }
        boolean created = open == null;
        if (created) {
            open = Alert.builder().device(threshold.getDevice()).threshold(threshold).parameter(event.parameter())
                    .status(AlertStatus.ACTIVE).triggeredAt(measuredAt).minValue(threshold.getMinValue())
                    .maxValue(threshold.getMaxValue()).episodeManaged(true).violationCount(0).build();
        }
        // Only overwrite the last violating value; a normal/recovery sample never replaces it.
        open.setValue(event.value());
        open.setAlertType(belowMin ? AlertType.BELOW_MIN : AlertType.ABOVE_MAX);
        open.setThresholdValue(belowMin ? threshold.getMinValue() : threshold.getMaxValue());
        open.setLastViolatedAt(measuredAt);
        open.setViolationCount(open.getViolationCount() + 1);
        open.setMessage(String.format("%s %s. Last violating value: %s, limit: %s", event.parameter(),
                belowMin ? "is below the minimum threshold" : "is above the maximum threshold", event.value(), open.getThresholdValue()));
        Alert saved = alertRepository.save(open);
        if (created) eventPublisher.publishEvent(new AlertCreatedEvent(saved.getId(), event.deviceId(), event.gardenId(), saved.getMessage()));
        return saved;
    }

    private boolean sameNumber(BigDecimal first, BigDecimal second) {
        return first == null ? second == null : second != null && first.compareTo(second) == 0;
    }

    private void closeEpisode(Alert alert, LocalDateTime endedAt, String reason) {
        alert.setEndedAt(endedAt);
        alert.setEndReason(reason);
        if (alert.getStatus() != AlertStatus.RESOLVED) {
            alert.setStatus(AlertStatus.RESOLVED);
            alert.setResolvedAt(endedAt);
        }
        // Flush the end before a replacement episode can hit the unique open index.
        alertRepository.saveAndFlush(alert);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DeviceAlertGroupResponse> getDeviceGroups(AlertStatus status, Pageable pageable) {
        return alertRepository.groupByDevice(status, pageable).map(group -> {
            var latest = status == null ? alertRepository.findFirstByDevice_IdOrderByLastViolatedAtDescTriggeredAtDescIdDesc(group.getDeviceId())
                    : alertRepository.findFirstByDevice_IdAndStatusOrderByLastViolatedAtDescTriggeredAtDescIdDesc(group.getDeviceId(), status);
            return new DeviceAlertGroupResponse(group.getDeviceId(), group.getDeviceName(), group.getDeviceCode(), group.getGardenName(),
                    group.getAlertCount(), group.getActiveCount(), group.getOpenCount(), group.getLatestAt(), latest.map(this::toResponse).orElse(null));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlertResponse> getAlerts(
            String deviceId,
            AlertStatus status,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    ) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        Specification<Alert> spec = (root, query, cb) ->
                cb.conjunction();

        if (deviceId != null && !deviceId.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("device").get("id"), deviceId));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }

        if (from != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(
                            root.get("triggeredAt"), from));
        }

        if (to != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(
                            root.get("triggeredAt"), to));
        }

        return alertRepository.findAll(spec, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AlertResponse getAlertById(String alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() ->
                        new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Alert")
                );

        return toResponse(alert);
    }

    @Override
    @Transactional
    public AlertResponse updateAlertStatus(
            String alertId,
            AlertStatus newStatus
    ) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() ->
                        new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Alert")
                );

        AlertStatus currentStatus = alert.getStatus();

        if (currentStatus == newStatus) {
            return toResponse(alert);
        }

        if (currentStatus == AlertStatus.RESOLVED) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        if (newStatus == AlertStatus.ACTIVE) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        if (newStatus == AlertStatus.ACKNOWLEDGED) {
            alert.setStatus(AlertStatus.ACKNOWLEDGED);
            alert.setAcknowledgedAt(LocalDateTime.now());
        } else if (newStatus == AlertStatus.RESOLVED) {
            alert.setStatus(AlertStatus.RESOLVED);
            alert.setResolvedAt(LocalDateTime.now());

            if (alert.getAcknowledgedAt() == null) {
                alert.setAcknowledgedAt(LocalDateTime.now());
            }
        }

        return toResponse(alertRepository.save(alert));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getAlertSummary() {
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("devices", alertRepository.countDevicesWithAlerts());
        summary.put("openEpisodes", alertRepository.countByEpisodeManagedTrueAndEndedAtIsNull());

        summary.put(
                "active",
                alertRepository.countByStatus(AlertStatus.ACTIVE)
        );
        summary.put(
                "acknowledged",
                alertRepository.countByStatus(AlertStatus.ACKNOWLEDGED)
        );
        summary.put(
                "resolved",
                alertRepository.countByStatus(AlertStatus.RESOLVED)
        );

        return summary;
    }

    private AlertResponse toResponse(Alert alert) {
        var device = alert.getDevice();
        var garden = device.getGarden();

        return AlertResponse.builder()
                .id(alert.getId())
                .deviceId(device.getId())
                .deviceCode(device.getDeviceCode())
                .deviceName(device.getName())
                .gardenId(garden.getId())
                .gardenName(garden.getName())
                .thresholdId(
                        alert.getThreshold() != null
                                ? alert.getThreshold().getId()
                                : null
                )
                .parameter(alert.getParameter())
                .value(alert.getValue())
                .thresholdValue(alert.getThresholdValue())
                .alertType(alert.getAlertType())
                .message(alert.getMessage())
                .status(alert.getStatus())
                .triggeredAt(alert.getTriggeredAt())
                .lastViolatedAt(alert.getLastViolatedAt())
                .minValue(alert.getMinValue() != null ? alert.getMinValue() : alert.getThreshold() != null ? alert.getThreshold().getMinValue() : null)
                .maxValue(alert.getMaxValue() != null ? alert.getMaxValue() : alert.getThreshold() != null ? alert.getThreshold().getMaxValue() : null)
                .thresholdSnapshot(alert.getMinValue() != null && alert.getMaxValue() != null)
                .violationCount(alert.getViolationCount())
                .episodeManaged(alert.isEpisodeManaged())
                .endedAt(alert.getEndedAt())
                .endReason(alert.getEndReason())
                .acknowledgedAt(alert.getAcknowledgedAt())
                .resolvedAt(alert.getResolvedAt())
                .build();
    }
}
