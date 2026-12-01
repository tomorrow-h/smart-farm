package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.schedule.DeviceScheduleRequest;
import com.api.smartfarm.services.schedule.DeviceScheduleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/device-schedules")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class DeviceScheduleController {
    private final DeviceScheduleService service;
    public record StatusRequest(@NotNull Boolean enabled) {}
    @GetMapping
    public ApiResponse list(@RequestParam(required = false) String deviceId) {
        return ApiResponse.ok("Device schedules retrieved", service.list(deviceId));
    }
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'IOT')")
    public ApiResponse create(@Valid @RequestBody DeviceScheduleRequest request) {
        return ApiResponse.created("Device schedule created", service.create(request));
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'IOT')")
    public ApiResponse update(@PathVariable String id, @Valid @RequestBody DeviceScheduleRequest request) {
        return ApiResponse.ok("Device schedule updated", service.update(id, request));
    }
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'IOT')")
    public ApiResponse status(@PathVariable String id, @Valid @RequestBody StatusRequest request) {
        return ApiResponse.ok("Device schedule status updated", service.status(id, request.enabled()));
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'IOT')")
    public ApiResponse delete(@PathVariable String id) {
        service.delete(id);
        return ApiResponse.ok("Device schedule deleted");
    }
}
