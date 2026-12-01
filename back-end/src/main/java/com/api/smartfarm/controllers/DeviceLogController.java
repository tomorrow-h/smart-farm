package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.response.devicelog.DeviceLogResponse;
import com.api.smartfarm.services.DeviceLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/device-logs")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'IOT')")
public class DeviceLogController {

    private final DeviceLogService deviceLogService;

    /** Global /api prefix is configured in ApiConfig. */
    @GetMapping
    public ApiResponse list(
            @RequestParam(required = false) String deviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size 1..100");
        }
        return ApiResponse.ok("Device logs retrieved",
                deviceLogService.list(deviceId, page, size)
                        .map(DeviceLogResponse::from));
    }
}