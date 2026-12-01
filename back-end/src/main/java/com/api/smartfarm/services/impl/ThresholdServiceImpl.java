package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.request.threshold.CreateThresholdRequest;
import com.api.smartfarm.dto.request.threshold.UpdateThresholdRequest;
import com.api.smartfarm.dto.request.threshold.UpdateThresholdStatusRequest;
import com.api.smartfarm.dto.response.threshold.ThresholdResponse;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.entities.Threshold;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.enums.Parameter;
import com.api.smartfarm.enums.RoleType;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.repositories.ThresholdRepository;
import com.api.smartfarm.repositories.UserRepository;
import com.api.smartfarm.services.ThresholdService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ThresholdServiceImpl implements ThresholdService {
    private final ThresholdRepository thresholdRepository;
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;

    @Override
    public Threshold findByDeviceAndParameter(
            String deviceId,
            Parameter parameter
    ) {
        return thresholdRepository
                .findByDeviceIdAndParameter(deviceId, parameter)
                .orElse(null);
    }

    private User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.RESOURCE_NOT_FOUND, "User");
        }

        return userRepository.findByUsernameWithRole(authentication.getName())
                .orElseThrow(() ->
                        new AppException(ErrorCode.RESOURCE_NOT_FOUND, "User"));
    }

    private boolean isAdmin(User user) {
        return user.getRole() != null
                && user.getRole().getName() == RoleType.ADMIN;
    }

    private Device findDevice(String deviceId) {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Device"));
    }

    private Threshold findThreshold(String thresholdId, User currentUser) {
        if (isAdmin(currentUser)) {
            return thresholdRepository.findById(thresholdId)
                    .orElseThrow(() ->
                            new AppException(
                                    ErrorCode.RESOURCE_NOT_FOUND,
                                    "Threshold"
                            ));
        }

        return thresholdRepository
                .findByIdAndUser_Id(thresholdId, currentUser.getId())
                .orElseThrow(() ->
                        new AppException(
                                ErrorCode.RESOURCE_NOT_FOUND,
                                "Threshold"
                        ));
    }

    private void validateRange(BigDecimal minValue, BigDecimal maxValue) {
        if (minValue.compareTo(maxValue) >= 0) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }
    }

    private ThresholdResponse toResponse(Threshold threshold) {
        Device device = threshold.getDevice();
        User user = threshold.getUser();

        return ThresholdResponse.builder()
                .id(threshold.getId())
                .deviceId(device.getId())
                .deviceCode(device.getDeviceCode())
                .deviceName(device.getName())
                .parameter(threshold.getParameter())
                .minValue(threshold.getMinValue())
                .maxValue(threshold.getMaxValue())
                .active(threshold.isActive())
                .createdById(user.getId())
                .createdByUsername(user.getUsername())
                .createdAt(threshold.getCreatedAt())
                .updatedAt(threshold.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ThresholdResponse> getThresholds(String deviceId) {
        User currentUser = getCurrentUser();

        List<Threshold> thresholds;

        if (isAdmin(currentUser)) {
            thresholds = deviceId == null || deviceId.isBlank()
                    ? thresholdRepository.findAllByOrderByCreatedAtDesc()
                    : thresholdRepository
                    .findAllByDevice_IdOrderByCreatedAtDesc(deviceId);
        } else {
            thresholds = deviceId == null || deviceId.isBlank()
                    ? thresholdRepository
                    .findAllByUser_IdOrderByCreatedAtDesc(
                            currentUser.getId()
                    )
                    : thresholdRepository
                    .findAllByUser_IdAndDevice_IdOrderByCreatedAtDesc(
                            currentUser.getId(),
                            deviceId
                    );
        }

        return thresholds.stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ThresholdResponse getThresholdById(String thresholdId) {
        User currentUser = getCurrentUser();
        return toResponse(findThreshold(thresholdId, currentUser));
    }

    @Override
    public ThresholdResponse createThreshold(CreateThresholdRequest request) {
        User currentUser = getCurrentUser();

        validateRange(request.getMinValue(), request.getMaxValue());

        Device device = findDevice(request.getDeviceId());

        if (thresholdRepository.existsByDevice_IdAndParameter(
                device.getId(),
                request.getParameter()
        )) {
            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "Threshold for this device and parameter"
            );
        }

        Threshold threshold = Threshold.builder()
                .device(device)
                .parameter(request.getParameter())
                .minValue(request.getMinValue())
                .maxValue(request.getMaxValue())
                .isActive(true)
                .user(currentUser)
                .build();

        return toResponse(thresholdRepository.save(threshold));
    }

    @Override
    public ThresholdResponse updateThreshold(
            String thresholdId,
            UpdateThresholdRequest request
    ) {
        User currentUser = getCurrentUser();
        Threshold threshold = findThreshold(thresholdId, currentUser);

        validateRange(request.getMinValue(), request.getMaxValue());

        threshold.setMinValue(request.getMinValue());
        threshold.setMaxValue(request.getMaxValue());

        return toResponse(thresholdRepository.save(threshold));
    }

    @Override
    public ThresholdResponse updateThresholdStatus(
            String thresholdId,
            UpdateThresholdStatusRequest request
    ) {
        User currentUser = getCurrentUser();
        Threshold threshold = findThreshold(thresholdId, currentUser);

        threshold.setActive(request.getActive());

        return toResponse(thresholdRepository.save(threshold));
    }
}
