
package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.request.device.AssignDeviceGardenRequest;
import com.api.smartfarm.dto.request.device.CreateDeviceRequest;
import com.api.smartfarm.dto.request.device.UpdateDeviceRequest;
import com.api.smartfarm.dto.request.device.UpdateDeviceStatusRequest;
import com.api.smartfarm.dto.response.device.DeviceResponse;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.entities.Garden;
import com.api.smartfarm.enums.DeviceState;
import com.api.smartfarm.enums.DeviceStatus;
import com.api.smartfarm.enums.DeviceType;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.mappers.DeviceMapper;
import com.api.smartfarm.repositories.AutomationRuleRepository;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.repositories.GardenRepository;
import com.api.smartfarm.repositories.ThresholdRepository;
import com.api.smartfarm.services.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.api.smartfarm.entities.AutomationRule;
import com.api.smartfarm.entities.Threshold;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final GardenRepository gardenRepository;
    private final DeviceMapper deviceMapper;
    private final AutomationRuleRepository automationRuleRepository;
    private final ThresholdRepository thresholdRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<DeviceResponse> getDevices(
            String keyword,
            String gardenId,
            DeviceStatus status,
            DeviceType deviceType,
            Pageable pageable
    ) {
        Specification<Device> spec =
                (root, query, cb) -> cb.conjunction();

        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";

            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(
                                    cb.lower(root.get("deviceCode")),
                                    pattern
                            ),
                            cb.like(
                                    cb.lower(root.get("name")),
                                    pattern
                            )
                    )
            );
        }

        if (gardenId != null && !gardenId.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("garden").get("id"), gardenId)
            );
        }

        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }

        if (deviceType != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("deviceType"), deviceType)
            );
        }

        return deviceRepository.findAll(spec, pageable)
                .map(deviceMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public DeviceResponse getDeviceById(String deviceId) {
        return deviceMapper.toResponse(findDevice(deviceId));
    }

    @Override
    public DeviceResponse createDevice(CreateDeviceRequest request) {
        if (deviceRepository.existsByDeviceCode(request.getDeviceCode().trim())) {
            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "Device code"
            );
        }

        Garden garden = findGarden(request.getGardenId());

        Device device = Device.builder()
                .garden(garden)
                .deviceCode(request.getDeviceCode().trim())
                .name(request.getName().trim())
                .deviceType(request.getDeviceType())
                .deviceModel(trimToNull(request.getDeviceModel()))
                .description(trimToNull(request.getDescription()))
                .status(DeviceStatus.OFFLINE)
                .state(DeviceState.OFF)
                .registeredAt(LocalDateTime.now())
                .build();

        return deviceMapper.toResponse(deviceRepository.save(device));
    }

    @Override
    public DeviceResponse updateDevice(
            String deviceId,
            UpdateDeviceRequest request
    ) {
        Device device = findDevice(deviceId);

        device.setName(request.getName().trim());
        device.setDeviceModel(trimToNull(request.getDeviceModel()));
        device.setDescription(trimToNull(request.getDescription()));

        return deviceMapper.toResponse(deviceRepository.save(device));
    }

    @Override
    public DeviceResponse updateDeviceStatus(
            String deviceId,
            UpdateDeviceStatusRequest request
    ) {
        Device device = findDevice(deviceId);
        DeviceStatus requestedStatus = request.getStatus();

        if (requestedStatus != DeviceStatus.INACTIVE
                && requestedStatus != DeviceStatus.OFFLINE) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        device.setStatus(requestedStatus);
        return deviceMapper.toResponse(deviceRepository.save(device));
    }

    @Override
    public DeviceResponse assignGarden(
            String deviceId,
            AssignDeviceGardenRequest request
    ) {
        Device device = findDevice(deviceId);
        Garden garden = findGarden(request.getGardenId());

        device.setGarden(garden);

        return deviceMapper.toResponse(deviceRepository.save(device));
    }

    private Device findDevice(String deviceId) {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() -> new AppException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Device"
                ));
    }

    private Garden findGarden(String gardenId) {
        return gardenRepository.findById(gardenId)
                .orElseThrow(() -> new AppException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Garden"
                ));
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    @Override
    public void deleteDevice(String deviceId) {
        Device device = findDevice(deviceId);

        if (device.getStatus() == DeviceStatus.INACTIVE) {
            return;
        }

        device.setStatus(DeviceStatus.INACTIVE);

        List<Threshold> thresholds =
                thresholdRepository.findAllByDevice_IdOrderByCreatedAtDesc(
                        deviceId
                );

        thresholds.forEach(threshold -> threshold.setActive(false));

        thresholdRepository.saveAll(thresholds);

        List<AutomationRule> rules =
                automationRuleRepository.findAllByEnabledTrue();

        rules.removeIf(rule -> {
            boolean isActuator =
                    rule.getActuatorDevice().getId().equals(deviceId);

            boolean isSensor =
                    rule.getThreshold().getDevice().getId().equals(deviceId);

            if (isActuator || isSensor) {
                rule.setEnabled(false);
                return false;
            }

            return true;
        });

        automationRuleRepository.saveAll(rules);

        deviceRepository.save(device);
    }
}
