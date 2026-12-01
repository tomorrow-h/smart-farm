package com.api.smartfarm.services.schedule;

import com.api.smartfarm.repositories.DeviceScheduleStateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor @Slf4j
public class DeviceScheduleJob {
    private final DeviceScheduleStateRepository states;
    private final DeviceScheduleExecutor executor;

    @Scheduled(fixedDelayString = "${app.device-schedules.poll-ms:15000}", initialDelayString = "${app.device-schedules.initial-delay-ms:10000}")
    public void tick() {
        for (String deviceId : states.findDeviceIds()) {
            try { executor.reconcile(deviceId); }
            catch (RuntimeException error) { log.error("Cannot reconcile device schedule: {}", deviceId, error); }
        }
    }
}
