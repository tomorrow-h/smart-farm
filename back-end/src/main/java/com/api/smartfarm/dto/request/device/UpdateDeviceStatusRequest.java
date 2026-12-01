
package com.api.smartfarm.dto.request.device;

import com.api.smartfarm.enums.DeviceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDeviceStatusRequest {

    @NotNull
    private DeviceStatus status;
}
