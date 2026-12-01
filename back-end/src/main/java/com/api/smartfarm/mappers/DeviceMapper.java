package com.api.smartfarm.mappers;

import com.api.smartfarm.dto.response.device.DeviceResponse;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.entities.Garden;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = RoleMapper.class)
public interface DeviceMapper {

    default DeviceResponse toResponse(Device device) {
        Garden garden = device.getGarden();

        return DeviceResponse.builder()
                .id(device.getId())
                .deviceCode(device.getDeviceCode())
                .name(device.getName())
                .deviceType(device.getDeviceType())
                .deviceModel(device.getDeviceModel())
                .status(device.getStatus())
                .state(device.getState())
                .description(device.getDescription())
                .gardenId(garden != null ? garden.getId() : null)
                .gardenCode(garden != null ? garden.getCode() : null)
                .gardenName(garden != null ? garden.getName() : null)
                .registeredAt(device.getRegisteredAt())
                .createdAt(device.getCreatedAt())
                .updatedAt(device.getUpdatedAt())
                .build();
    }
}
