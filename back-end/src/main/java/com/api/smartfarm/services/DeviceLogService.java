package com.api.smartfarm.services;

import com.api.smartfarm.entities.DeviceLog;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import org.springframework.data.domain.Page;

public interface DeviceLogService {

    public void recordSensorReading(SensorReadingCreatedEvent event);

    public Page<DeviceLog> list(String deviceId, int page, int size);
}