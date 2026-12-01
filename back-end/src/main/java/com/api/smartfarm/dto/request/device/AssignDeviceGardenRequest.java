
package com.api.smartfarm.dto.request.device;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssignDeviceGardenRequest {

    @NotBlank
    private String gardenId;
}
