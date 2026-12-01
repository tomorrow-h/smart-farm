package com.api.smartfarm.dto.response.device;

import com.api.smartfarm.enums.DeviceState;
import com.api.smartfarm.enums.DeviceStatus;
import com.api.smartfarm.enums.DeviceType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DeviceResponse {

    private String id;
    private String deviceCode;
    private String name;
    private DeviceType deviceType;
    private String deviceModel;
    private DeviceStatus status;
    private DeviceState state;
    private String description;

    private String gardenId;
    private String gardenCode;
    private String gardenName;

    private LocalDateTime registeredAt;
    private LocalDateTime lastSeenAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}