package com.api.smartfarm.observers.sensor;

import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.services.DeviceLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Device logging must never abort or roll back a valid sensor reading. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceLogObserver {

    private final DeviceLogService deviceLogService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSensorReadingCreated(SensorReadingCreatedEvent event) {
        try {
            deviceLogService.recordSensorReading(event);
        } catch (RuntimeException ex) {
            log.warn("Device log could not be saved: device={}, reading={}",
                    event.deviceId(), event.sensorReadingId(), ex);
        }
    }
}