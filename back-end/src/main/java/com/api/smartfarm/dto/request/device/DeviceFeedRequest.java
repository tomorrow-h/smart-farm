package com.api.smartfarm.dto.request.device;

import com.api.smartfarm.enums.CommandType;
import com.api.smartfarm.enums.DeviceDirection;
import com.api.smartfarm.enums.Parameter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DeviceFeedRequest {
    @NotBlank @Size(max = 100)
    @Pattern(regexp = "[a-zA-Z0-9_-]+")
    private String groupKey;

    @NotBlank @Size(max = 100)
    @Pattern(regexp = "[a-zA-Z0-9_.-]+")
    private String feedKey;

    private Parameter parameter;

    private CommandType commandType;

    @NotNull
    private DeviceDirection direction;
}