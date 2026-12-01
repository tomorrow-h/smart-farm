package com.api.smartfarm.services.impl;

import com.api.smartfarm.entities.DeviceLog;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.repositories.DeviceLogRepository;
import com.api.smartfarm.services.DeviceLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceLogServiceImpl implements DeviceLogService {
    private final DeviceLogRepository repository;

    /** Called only after the original reading transaction has committed. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void recordSensorReading(SensorReadingCreatedEvent event) {
        DeviceLog log = DeviceLog.builder()
                .deviceId(event.deviceId())
                .sensorReadingId(event.sensorReadingId())
                .eventType("DATA_RECEIVED")
                .action("RECEIVE_SENSOR_DATA")
                .description(String.format("Received %s reading: %s %s",
                        event.parameter(), event.value(),
                        event.unit() == null ? "" : event.unit()))
                .build();
        repository.saveAndFlush(log);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<DeviceLog> list(String deviceId, int page, int size) {
        var paging = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id")));
        return deviceId == null || deviceId.isBlank()
                ? repository.findAll(paging)
                : repository.findByDeviceId(deviceId, paging);
    }
}