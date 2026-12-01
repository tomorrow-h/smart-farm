package com.api.smartfarm.dto.request.alert;

import com.api.smartfarm.enums.AlertStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateAlertStatusRequest {

    @NotNull
    private AlertStatus status;
}