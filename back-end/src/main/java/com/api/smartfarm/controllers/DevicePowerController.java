
package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.services.DevicePowerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/devices/{deviceId}/power")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'IOT')")
public class DevicePowerController {

    private final DevicePowerService devicePowerService;

    public record PowerRequest(
            @NotNull Boolean on
    ) {}

    public record PowerResponse(
            String feedKey,
            String command,
            boolean auditRecorded
    ) {}

    @PostMapping
    public ApiResponse setPower(
            @PathVariable String deviceId,
            @Valid @RequestBody PowerRequest request,
            @AuthenticationPrincipal User operator
    ) {
        PowerResponse response = devicePowerService.setPower(
                deviceId,
                request.on(),
                operator
        );

        return ApiResponse.ok(
                "Command published (device confirmation pending)",
                response
        );
    }
}
