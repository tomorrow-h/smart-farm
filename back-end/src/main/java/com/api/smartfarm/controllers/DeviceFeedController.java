package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.device.DeviceFeedRequest;
import com.api.smartfarm.services.DeviceFeedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/devices/{deviceId}/feeds")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class DeviceFeedController {
    private final DeviceFeedService feeds;

    @GetMapping
    public ApiResponse list(@PathVariable String deviceId) {
        return ApiResponse.ok("Get device feeds successfully", feeds.list(deviceId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse add(@PathVariable String deviceId,
                           @Valid @RequestBody DeviceFeedRequest request) {
        return ApiResponse.created("Device feed registered", feeds.add(deviceId, request));
    }

    @DeleteMapping("/{feedId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse delete(@PathVariable String deviceId,
                              @PathVariable String feedId) {
        feeds.delete(deviceId, feedId);
        return ApiResponse.ok("Device feed removed");
    }
}