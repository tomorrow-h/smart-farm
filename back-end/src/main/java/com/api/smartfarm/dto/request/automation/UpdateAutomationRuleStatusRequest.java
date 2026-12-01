package com.api.smartfarm.dto.request.automation;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateAutomationRuleStatusRequest {

    @NotNull(message = "enabled is required")
    private Boolean enabled;
}
