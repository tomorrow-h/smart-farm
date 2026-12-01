package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.alert.UpdateAlertStatusRequest;
import com.api.smartfarm.enums.AlertStatus;
import com.api.smartfarm.services.AlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ApiResponse getAlerts(
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new com.api.smartfarm.exceptions.AppException(
                    com.api.smartfarm.enums.ErrorCode.VALIDATION_ERROR
            );
        }

        var pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "lastViolatedAt", "triggeredAt", "id")
        );

        return ApiResponse.ok(
                "Retrieved alerts successfully",
                alertService.getAlerts(deviceId, status, from, to, pageable)
        );
    }

    @GetMapping("/groups")
    public ApiResponse getDeviceGroups(@RequestParam(required = false) AlertStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new com.api.smartfarm.exceptions.AppException(com.api.smartfarm.enums.ErrorCode.VALIDATION_ERROR);
        }
        return ApiResponse.ok("Alert device groups retrieved", alertService.getDeviceGroups(status, PageRequest.of(page, size)));
    }

    @GetMapping("/{alertId}")
    public ApiResponse getAlertById(
            @PathVariable String alertId
    ) {
        return ApiResponse.ok(
                "Retrieved alert successfully",
                alertService.getAlertById(alertId)
        );
    }

    @PatchMapping("/{alertId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse updateAlertStatus(
            @PathVariable String alertId,
            @Valid @RequestBody UpdateAlertStatusRequest request
    ) {
        return ApiResponse.ok(
                "Updated alert status successfully",
                alertService.updateAlertStatus(
                        alertId,
                        request.getStatus()
                )
        );
    }

    @GetMapping("/summary")
    public ApiResponse getAlertSummary() {
        return ApiResponse.ok(
                "Retrieved alert summary successfully",
                alertService.getAlertSummary()
        );
    }
}
