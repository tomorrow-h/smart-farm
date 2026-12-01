package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.garden.CreateGardenRequest;
import com.api.smartfarm.services.GardenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gardens")
@RequiredArgsConstructor
public class GardenController {

    private final GardenService gardenService;

    @GetMapping
    public ApiResponse getGardenOptions() {
        return ApiResponse.ok(
                "Gardens retrieved successfully",
                gardenService.getGardenOptions()
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse createGarden(
            @Valid @RequestBody CreateGardenRequest request
    ) {
        return ApiResponse.created(
                "Garden created successfully",
                gardenService.createGarden(request)
        );
    }
}