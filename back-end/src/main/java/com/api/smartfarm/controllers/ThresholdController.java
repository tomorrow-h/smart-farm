package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.threshold.CreateThresholdRequest;
import com.api.smartfarm.dto.request.threshold.UpdateThresholdRequest;
import com.api.smartfarm.dto.request.threshold.UpdateThresholdStatusRequest;
import com.api.smartfarm.services.ThresholdService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/thresholds")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class ThresholdController {

    private final ThresholdService thresholdService;

    @GetMapping
    public ApiResponse getThresholds(
            @RequestParam(required = false) String deviceId
    ) {
        return ApiResponse.ok(
                "Thresholds retrieved successfully",
                thresholdService.getThresholds(deviceId)
        );
    }

    @GetMapping("/{thresholdId}")
    public ApiResponse getThresholdById(
            @PathVariable String thresholdId
    ) {
        return ApiResponse.ok(
                "Threshold retrieved successfully",
                thresholdService.getThresholdById(thresholdId)
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse createThreshold(
            @Valid @RequestBody CreateThresholdRequest request
    ) {
        return ApiResponse.created(
                "Threshold created successfully",
                thresholdService.createThreshold(request)
        );
    }

    @PutMapping("/{thresholdId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse updateThreshold(
            @PathVariable String thresholdId,
            @Valid @RequestBody UpdateThresholdRequest request
    ) {
        return ApiResponse.ok(
                "Threshold updated successfully",
                thresholdService.updateThreshold(thresholdId, request)
        );
    }

    @PatchMapping("/{thresholdId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse updateThresholdStatus(
            @PathVariable String thresholdId,
            @Valid @RequestBody UpdateThresholdStatusRequest request
    ) {
        return ApiResponse.ok(
                "Threshold status updated successfully",
                thresholdService.updateThresholdStatus(thresholdId, request)
        );
    }
}