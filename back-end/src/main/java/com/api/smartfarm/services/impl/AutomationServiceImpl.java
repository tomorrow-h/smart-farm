package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.request.automation.CreateAutomationRuleRequest;
import com.api.smartfarm.dto.request.automation.UpdateAutomationRuleRequest;
import com.api.smartfarm.dto.request.automation.UpdateAutomationRuleStatusRequest;
import com.api.smartfarm.dto.response.automation.AutomationRuleResponse;
import com.api.smartfarm.entities.AutomationRule;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.entities.Threshold;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.enums.DeviceType;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.enums.RecoveryCondition;
import com.api.smartfarm.enums.RoleType;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.AutomationRuleRepository;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.repositories.ThresholdRepository;
import com.api.smartfarm.repositories.UserRepository;
import com.api.smartfarm.services.AutomationService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AutomationServiceImpl implements AutomationService {

    private final AutomationRuleRepository automationRuleRepository;
    private final ThresholdRepository thresholdRepository;
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;

    // =========================================================
    // AUTHENTICATION
    // =========================================================

    private User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        return userRepository.findByUsernameWithRole(authentication.getName())
                .orElseThrow(() ->
                        new AppException(
                                ErrorCode.RESOURCE_NOT_FOUND,
                                "User"
                        )
                );
    }

    private boolean isAdmin(User user) {
        return user.getRole() != null
                && user.getRole().getName() == RoleType.ADMIN;
    }

    // =========================================================
    // FIND AND CHECK ACCESS
    // =========================================================

    private AutomationRule findAccessibleRule(
            String ruleId,
            User user
    ) {
        AutomationRule rule = automationRuleRepository.findById(ruleId)
                .orElseThrow(() ->
                        new AppException(
                                ErrorCode.RESOURCE_NOT_FOUND,
                                "Automation rule"
                        )
                );

        if (!isAdmin(user)
                && (rule.getThreshold().getUser() == null
                || !rule.getThreshold()
                .getUser()
                .getId()
                .equals(user.getId()))) {

            throw new AppException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Automation rule"
            );
        }

        return rule;
    }

    private Threshold findAccessibleThreshold(
            String thresholdId,
            User user
    ) {
        if (isAdmin(user)) {
            return thresholdRepository.findById(thresholdId)
                    .orElseThrow(() ->
                            new AppException(
                                    ErrorCode.RESOURCE_NOT_FOUND,
                                    "Threshold"
                            )
                    );
        }

        return thresholdRepository.findByIdAndUser_Id(
                        thresholdId,
                        user.getId()
                )
                .orElseThrow(() ->
                        new AppException(
                                ErrorCode.RESOURCE_NOT_FOUND,
                                "Threshold"
                        )
                );
    }

    private Device findAndValidateActuator(
            String deviceId,
            Threshold threshold
    ) {
        Device actuator = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new AppException(
                                ErrorCode.RESOURCE_NOT_FOUND,
                                "Device"
                        )
                );

        // Chỉ cho phép chọn thiết bị chấp hành.
        if (actuator.getDeviceType() != DeviceType.ACTUATOR) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        // Sensor và actuator phải thuộc cùng một garden.
        if (threshold.getDevice() == null
                || threshold.getDevice().getGarden() == null
                || actuator.getGarden() == null
                || !threshold.getDevice()
                .getGarden()
                .getId()
                .equals(actuator.getGarden().getId())) {

            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        return actuator;
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    private void validateRecoveryConfig(
            BigDecimal recoveryValue,
            RecoveryCondition recoveryCondition
    ) {
        // Không cấu hình recovery: cho phép.
        if (recoveryValue == null && recoveryCondition == null) {
            return;
        }

        // Nếu đã cấu hình thì phải có đủ cả hai trường.
        if (recoveryValue == null || recoveryCondition == null) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }
    }

    private void validateNoDuplicate(
            String thresholdId,
            String actuatorDeviceId,
            String currentRuleId
    ) {
        boolean duplicate = automationRuleRepository.findAll()
                .stream()
                .anyMatch(rule ->
                        Objects.equals(
                                rule.getThreshold().getId(),
                                thresholdId
                        )
                                && Objects.equals(
                                rule.getActuatorDevice().getId(),
                                actuatorDeviceId
                        )
                                && !Objects.equals(
                                rule.getId(),
                                currentRuleId
                        )
                );

        if (duplicate) {
            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "Automation rule for this threshold and actuator"
            );
        }
    }

    // =========================================================
    // ENTITY -> RESPONSE DTO
    // =========================================================

    private AutomationRuleResponse toResponse(
            AutomationRule rule
    ) {
        Threshold threshold = rule.getThreshold();
        Device sensor = threshold.getDevice();
        Device actuator = rule.getActuatorDevice();

        return AutomationRuleResponse.builder()
                .id(rule.getId())

                .thresholdId(threshold.getId())

                .sensorDeviceId(sensor.getId())
                .sensorDeviceName(sensor.getName())

                .parameter(threshold.getParameter())
                .minValue(threshold.getMinValue())
                .maxValue(threshold.getMaxValue())

                .actuatorDeviceId(actuator.getId())
                .actuatorDeviceName(actuator.getName())

                .belowMinOn(rule.isBelowMinOn())
                .aboveMaxOn(rule.isAboveMaxOn())

                .recoveryValue(rule.getRecoveryValue())
                .recoveryCondition(rule.getRecoveryCondition())

                .enabled(rule.isEnabled())
                .lastCommand(rule.getLastCommand())

                .createdAt(rule.getCreatedAt())
                .updatedAt(rule.getUpdatedAt())

                .build();
    }

    // =========================================================
    // GET ALL AUTOMATION RULES
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<AutomationRuleResponse> getAutomationRules(
            String thresholdId,
            String actuatorDeviceId,
            Boolean enabled
    ) {
        User user = getCurrentUser();

        return automationRuleRepository.findAll()
                .stream()

                // Chỉ lấy rule của user hiện tại, trừ ADMIN.
                .filter(rule ->
                        isAdmin(user)
                                || (rule.getThreshold().getUser() != null
                                && rule.getThreshold()
                                .getUser()
                                .getId()
                                .equals(user.getId()))
                )

                // Lọc theo threshold.
                .filter(rule ->
                        thresholdId == null
                                || thresholdId.isBlank()
                                || rule.getThreshold()
                                .getId()
                                .equals(thresholdId)
                )

                // Lọc theo actuator.
                .filter(rule ->
                        actuatorDeviceId == null
                                || actuatorDeviceId.isBlank()
                                || rule.getActuatorDevice()
                                .getId()
                                .equals(actuatorDeviceId)
                )

                // Lọc theo trạng thái enabled.
                .filter(rule ->
                        enabled == null
                                || rule.isEnabled() == enabled
                )

                .map(this::toResponse)
                .toList();
    }

    // =========================================================
    // GET AUTOMATION RULE BY ID
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public AutomationRuleResponse getAutomationRuleById(
            String ruleId
    ) {
        User user = getCurrentUser();

        AutomationRule rule = findAccessibleRule(ruleId, user);

        return toResponse(rule);
    }

    // =========================================================
    // CREATE AUTOMATION RULE
    // =========================================================

    @Override
    @Transactional
    public AutomationRuleResponse createAutomationRule(
            CreateAutomationRuleRequest request
    ) {
        User currentUser = getCurrentUser();

        Threshold threshold = findAccessibleThreshold(
                request.getThresholdId(),
                currentUser
        );

        Device actuator = findAndValidateActuator(
                request.getActuatorDeviceId(),
                threshold
        );

        validateRecoveryConfig(
                request.getRecoveryValue(),
                request.getRecoveryCondition()
        );

        validateNoDuplicate(
                threshold.getId(),
                actuator.getId(),
                null
        );

        AutomationRule rule = AutomationRule.builder()
                .threshold(threshold)
                .actuatorDevice(actuator)

                .belowMinOn(
                        Boolean.TRUE.equals(request.getBelowMinOn())
                )
                .aboveMaxOn(
                        Boolean.TRUE.equals(request.getAboveMaxOn())
                )

                .recoveryValue(request.getRecoveryValue())
                .recoveryCondition(request.getRecoveryCondition())

                .enabled(
                        request.getEnabled() == null
                                || request.getEnabled()
                )

                .lastCommand(null)

                .build();

        AutomationRule savedRule =
                automationRuleRepository.save(rule);

        return toResponse(savedRule);
    }

    // =========================================================
    // UPDATE AUTOMATION RULE
    // =========================================================

    @Override
    @Transactional
    public AutomationRuleResponse updateAutomationRule(
            String ruleId,
            UpdateAutomationRuleRequest request
    ) {
        User currentUser = getCurrentUser();

        AutomationRule rule = findAccessibleRule(
                ruleId,
                currentUser
        );

        Threshold threshold = findAccessibleThreshold(
                request.getThresholdId(),
                currentUser
        );

        Device actuator = findAndValidateActuator(
                request.getActuatorDeviceId(),
                threshold
        );

        validateRecoveryConfig(
                request.getRecoveryValue(),
                request.getRecoveryCondition()
        );

        validateNoDuplicate(
                threshold.getId(),
                actuator.getId(),
                rule.getId()
        );

        // Kiểm tra cấu hình có thay đổi không.
        boolean conditionChanged =
                !Objects.equals(
                        rule.getThreshold().getId(),
                        threshold.getId()
                )
                        || !Objects.equals(
                        rule.getActuatorDevice().getId(),
                        actuator.getId()
                )
                        || rule.isBelowMinOn()
                        != Boolean.TRUE.equals(request.getBelowMinOn())
                        || rule.isAboveMaxOn()
                        != Boolean.TRUE.equals(request.getAboveMaxOn())
                        || !Objects.equals(
                        rule.getRecoveryValue(),
                        request.getRecoveryValue()
                )
                        || rule.getRecoveryCondition()
                        != request.getRecoveryCondition();

        // Cập nhật cấu hình.
        rule.setThreshold(threshold);
        rule.setActuatorDevice(actuator);

        rule.setBelowMinOn(
                Boolean.TRUE.equals(request.getBelowMinOn())
        );

        rule.setAboveMaxOn(
                Boolean.TRUE.equals(request.getAboveMaxOn())
        );

        rule.setRecoveryValue(request.getRecoveryValue());
        rule.setRecoveryCondition(request.getRecoveryCondition());

        if (request.getEnabled() != null) {
            rule.setEnabled(request.getEnabled());
        }

        // Xóa lệnh ghi nhớ cũ khi cấu hình thay đổi.
        if (conditionChanged) {
            rule.setLastCommand(null);
        }

        AutomationRule savedRule =
                automationRuleRepository.save(rule);

        return toResponse(savedRule);
    }

    // =========================================================
    // UPDATE AUTOMATION RULE STATUS
    // =========================================================

    @Override
    @Transactional
    public AutomationRuleResponse updateAutomationRuleStatus(
            String ruleId,
            UpdateAutomationRuleStatusRequest request
    ) {
        User currentUser = getCurrentUser();

        AutomationRule rule = findAccessibleRule(
                ruleId,
                currentUser
        );

        if (request.getEnabled() == null) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        rule.setEnabled(request.getEnabled());

        // Chỉ bật/tắt automation; không trực tiếp điều khiển actuator.
        if (!request.getEnabled()) {
            rule.setLastCommand(null);
        }

        AutomationRule savedRule =
                automationRuleRepository.save(rule);

        return toResponse(savedRule);
    }

    // =========================================================
    // DELETE AUTOMATION RULE
    // =========================================================

    @Override
    @Transactional
    public void deleteAutomationRule(String ruleId) {
        User currentUser = getCurrentUser();

        AutomationRule rule = findAccessibleRule(
                ruleId,
                currentUser
        );

        automationRuleRepository.delete(rule);
    }
}