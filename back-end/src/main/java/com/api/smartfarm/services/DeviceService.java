
package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.device.AssignDeviceGardenRequest;
import com.api.smartfarm.dto.request.device.CreateDeviceRequest;
import com.api.smartfarm.dto.request.device.UpdateDeviceRequest;
import com.api.smartfarm.dto.request.device.UpdateDeviceStatusRequest;
import com.api.smartfarm.dto.response.device.DeviceResponse;
import com.api.smartfarm.enums.DeviceStatus;
import com.api.smartfarm.enums.DeviceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DeviceService {

    Page<DeviceResponse> getDevices(
            String keyword,
            String gardenId,
            DeviceStatus status,
            DeviceType deviceType,
            Pageable pageable
    );

    DeviceResponse getDeviceById(String deviceId);

    DeviceResponse createDevice(CreateDeviceRequest request);

    DeviceResponse updateDevice(
            String deviceId,
            UpdateDeviceRequest request
    );

    void deleteDevice(String deviceId);

    DeviceResponse updateDeviceStatus(
            String deviceId,
            UpdateDeviceStatusRequest request
    );

    DeviceResponse assignGarden(
            String deviceId,
            AssignDeviceGardenRequest request
    );
}
