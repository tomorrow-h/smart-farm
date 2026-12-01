package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.automation.CreateAutomationRuleRequest;
import com.api.smartfarm.dto.request.automation.UpdateAutomationRuleRequest;
import com.api.smartfarm.dto.request.automation.UpdateAutomationRuleStatusRequest;
import com.api.smartfarm.services.AutomationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/automation-rules")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AutomationController {

    private final AutomationService automationService;

    @GetMapping
    public ApiResponse getAutomationRules(
            @RequestParam(required = false) String thresholdId,
            @RequestParam(required = false) String actuatorDeviceId,
            @RequestParam(required = false) Boolean enabled
    ) {
        return ApiResponse.ok(
                "Automation rules retrieved successfully",
                automationService.getAutomationRules(thresholdId, actuatorDeviceId, enabled)
        );
    }

    @GetMapping("/{ruleId}")
    public ApiResponse getAutomationRuleById(@PathVariable String ruleId) {
        return ApiResponse.ok(
                "Automation rule retrieved successfully",
                automationService.getAutomationRuleById(ruleId)
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse createAutomationRule(
            @Valid @RequestBody CreateAutomationRuleRequest request
    ) {
        return ApiResponse.created(
                "Automation rule created successfully",
                automationService.createAutomationRule(request)
        );
    }

    @PutMapping("/{ruleId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse updateAutomationRule(
            @PathVariable String ruleId,
            @Valid @RequestBody UpdateAutomationRuleRequest request
    ) {
        return ApiResponse.ok(
                "Automation rule updated successfully",
                automationService.updateAutomationRule(ruleId, request)
        );
    }

    @PatchMapping("/{ruleId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse updateAutomationRuleStatus(
            @PathVariable String ruleId,
            @Valid @RequestBody UpdateAutomationRuleStatusRequest request
    ) {
        return ApiResponse.ok(
                "Automation rule status updated successfully",
                automationService.updateAutomationRuleStatus(ruleId, request)
        );
    }

    @DeleteMapping("/{ruleId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FARMER')")
    public ApiResponse deleteAutomationRule(@PathVariable String ruleId) {
        automationService.deleteAutomationRule(ruleId);
        return ApiResponse.ok("Automation rule deleted successfully");
    }
}
