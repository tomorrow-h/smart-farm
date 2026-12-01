package com.api.smartfarm.dto.request.threshold;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateThresholdStatusRequest {

    @NotNull(message = "Active status is required")
    private Boolean active;
}