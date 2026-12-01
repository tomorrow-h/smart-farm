
package com.api.smartfarm.dto.request.device;

import com.api.smartfarm.enums.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateDeviceRequest {

    @NotBlank
    @Size(max = 10)
    private String deviceCode;

    @NotBlank
    @Size(max = 255)
    private String name;

    @NotNull
    private DeviceType deviceType;

    @Size(max = 255)
    private String deviceModel;

    @NotBlank
    private String gardenId;

    private String description;
}
