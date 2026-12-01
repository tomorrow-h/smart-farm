package com.api.smartfarm.services.schedule;

import com.api.smartfarm.entities.*;
import com.api.smartfarm.enums.*;
import com.api.smartfarm.repositories.*;
import com.api.smartfarm.services.DevicePowerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;

@Service @RequiredArgsConstructor @Slf4j
public class DeviceScheduleExecutor {
    private final DeviceScheduleRepository schedules;
    private final DeviceScheduleStateRepository states;
    private final DevicePowerService power;
    private final Clock deviceScheduleClock;

    @Transactional
    public void reconcile(String deviceId) {
        // A database lock prevents duplicate ticks when more than one backend is running.
        DeviceScheduleState state = states.lockByDeviceId(deviceId).orElse(null);
        if (state == null) return;
        Device device = state.getDevice();
        var rules = schedules.findByDevice_IdOrderByCreatedAtDesc(deviceId);
        LocalDateTime now = LocalDateTime.now(deviceScheduleClock);
        boolean enabled = rules.stream().anyMatch(DeviceSchedule::isEnabled) && device.getStatus() != DeviceStatus.INACTIVE;
        boolean desiredOn = enabled && rules.stream().anyMatch(rule -> rule.isEnabled() &&
                ScheduleWindow.contains(now, rule.getStartTime(), rule.getEndTime(), rule.getDaysOfWeek()));
        boolean commandedOn = device.getState() == DeviceState.ON;
        // A disabled/deleted schedule only sends a final OFF if the scheduler last sent ON.
        if (state.isLastCommandOn() == desiredOn && (!enabled || commandedOn == desiredOn)) {
            state.setLastError(null);
            return;
        }
        try {
            power.setScheduledPower(deviceId, desiredOn);
            state.setLastCommandOn(desiredOn);
            state.setLastCommandAt(now);
            state.setLastError(null);
        } catch (RuntimeException error) {
            // Do not advance command state after a failed publish. The next tick retries.
            String message = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
            state.setLastError(message.substring(0, Math.min(1000, message.length())));
            log.warn("Scheduled command failed: device={}, on={}, reason={}", deviceId, desiredOn, message);
        }
    }
}
