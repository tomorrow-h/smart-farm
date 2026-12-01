package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.device.AssignDeviceGardenRequest;
import com.api.smartfarm.dto.request.device.CreateDeviceRequest;
import com.api.smartfarm.dto.request.device.UpdateDeviceRequest;
import com.api.smartfarm.dto.request.device.UpdateDeviceStatusRequest;
import com.api.smartfarm.enums.DeviceStatus;
import com.api.smartfarm.enums.DeviceType;
import com.api.smartfarm.services.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping
    public ApiResponse getDevices(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String gardenId,
            @RequestParam(required = false) DeviceStatus status,
            @RequestParam(required = false) DeviceType deviceType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new com.api.smartfarm.exceptions.AppException(
                    com.api.smartfarm.enums.ErrorCode.VALIDATION_ERROR
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return ApiResponse.ok(
                "Get devices successfully",
                deviceService.getDevices(
                        keyword,
                        gardenId,
                        status,
                        deviceType,
                        pageable
                )
        );
    }

    @GetMapping("/{deviceId}")
    public ApiResponse getDeviceById(
            @PathVariable String deviceId
    ) {
        return ApiResponse.ok(
                "Get device successfully",
                deviceService.getDeviceById(deviceId)
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse createDevice(
            @Valid @RequestBody CreateDeviceRequest request
    ) {
        return ApiResponse.created(
                "Create device successfully",
                deviceService.createDevice(request)
        );
    }

    @PutMapping("/{deviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse updateDevice(
            @PathVariable String deviceId,
            @Valid @RequestBody UpdateDeviceRequest request
    ) {
        return ApiResponse.ok(
                "Update device successfully",
                deviceService.updateDevice(deviceId, request)
        );
    }

    @DeleteMapping("/{deviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse deleteDevice(
            @PathVariable String deviceId
    ) {
        deviceService.deleteDevice(deviceId);

        return ApiResponse.ok(
                "Delete device successfully",
                null
        );
    }

    @PatchMapping("/{deviceId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse updateDeviceStatus(
            @PathVariable String deviceId,
            @Valid @RequestBody UpdateDeviceStatusRequest request
    ) {
        return ApiResponse.ok(
                "Update device status successfully",
                deviceService.updateDeviceStatus(deviceId, request)
        );
    }

    @PatchMapping("/{deviceId}/garden")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse assignGarden(
            @PathVariable String deviceId,
            @Valid @RequestBody AssignDeviceGardenRequest request
    ) {
        return ApiResponse.ok(
                "Assign device to garden successfully",
                deviceService.assignGarden(deviceId, request)
        );
    }
}