package com.api.smartfarm.services.schedule;

import com.api.smartfarm.entities.*;
import com.api.smartfarm.enums.*;
import com.api.smartfarm.repositories.*;
import com.api.smartfarm.services.DevicePowerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeviceScheduleExecutorTest {
    private DeviceScheduleRepository schedules;
    private DeviceScheduleStateRepository states;
    private DevicePowerService power;
    private DeviceScheduleExecutor executor;
    private Device device;
    private DeviceScheduleState state;

    @BeforeEach void setup() {
        schedules = mock(DeviceScheduleRepository.class);
        states = mock(DeviceScheduleStateRepository.class);
        power = mock(DevicePowerService.class);
        // Monday 06:10 in Vietnam; Sunday 23:10 UTC.
        Clock clock = Clock.fixed(Instant.parse("2026-11-15T23:10:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
        executor = new DeviceScheduleExecutor(schedules, states, power, clock);
        device = new Device(); device.setId("d1"); device.setDeviceType(DeviceType.ACTUATOR);
        device.setStatus(DeviceStatus.ONLINE); device.setState(DeviceState.OFF);
        state = new DeviceScheduleState(); state.setDevice(device);
        when(states.lockByDeviceId("d1")).thenReturn(Optional.of(state));
    }
    private DeviceSchedule rule(String start, String end, boolean enabled) {
        DeviceSchedule rule = new DeviceSchedule(); rule.setDevice(device); rule.setEnabled(enabled);
        rule.setStartTime(LocalTime.parse(start)); rule.setEndTime(LocalTime.parse(end)); rule.setDaysOfWeek(Set.of(1));
        return rule;
    }
    @Test void publishesOnUsingVietnamTimeAndDoesNotRepeatSuccessfulCommand() {
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of(rule("06:00", "06:15", true)));
        executor.reconcile("d1");
        assertTrue(state.isLastCommandOn()); assertNotNull(state.getLastCommandAt());
        device.setState(DeviceState.ON);
        executor.reconcile("d1");
        verify(power, times(1)).setScheduledPower("d1", true);
    }
    @Test void overlappingSchedulesDoNotSendAnEarlyOff() {
        state.setLastCommandOn(true); device.setState(DeviceState.ON);
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of(rule("05:00", "06:05", true), rule("06:00", "06:30", true)));
        executor.reconcile("d1"); verifyNoInteractions(power);
    }
    @Test void missedEndAfterRestartAndDeletedLastScheduleBothSendOff() {
        state.setLastCommandOn(true); device.setState(DeviceState.ON);
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of(rule("05:00", "06:00", true)));
        executor.reconcile("d1"); verify(power).setScheduledPower("d1", false);
        state.setLastCommandOn(true);
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of());
        executor.reconcile("d1"); verify(power, times(2)).setScheduledPower("d1", false);
    }
    @Test void disabledScheduleStopsPreviouslyScheduledRunButDoesNotOwnManualPowerAfterward() {
        state.setLastCommandOn(true); device.setState(DeviceState.ON);
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of(rule("06:00", "06:30", false)));
        executor.reconcile("d1");
        assertFalse(state.isLastCommandOn());
        executor.reconcile("d1");
        verify(power, times(1)).setScheduledPower("d1", false);
    }
    @Test void failedPublishIsRetriedWithoutRecordingSuccess() {
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of(rule("06:00", "06:15", true)));
        when(power.setScheduledPower("d1", true)).thenThrow(new IllegalStateException("MQTT offline"));
        executor.reconcile("d1"); executor.reconcile("d1");
        assertFalse(state.isLastCommandOn()); assertNull(state.getLastCommandAt());
        assertEquals("MQTT offline", state.getLastError());
        verify(power, times(2)).setScheduledPower("d1", true);
    }
    @Test void inactiveDeviceCannotStartAndRunningDeviceReceivesFinalOff() {
        device.setStatus(DeviceStatus.INACTIVE);
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of(rule("06:00", "06:15", true)));
        executor.reconcile("d1"); verifyNoInteractions(power);
        state.setLastCommandOn(true); device.setState(DeviceState.ON);
        executor.reconcile("d1"); verify(power).setScheduledPower("d1", false);
    }
    @Test void enabledScheduleReassertsItsCommandAfterManualOverride() {
        state.setLastCommandOn(true); device.setState(DeviceState.OFF);
        when(schedules.findByDevice_IdOrderByCreatedAtDesc("d1")).thenReturn(List.of(rule("06:00", "06:15", true)));
        executor.reconcile("d1"); verify(power).setScheduledPower("d1", true);
    }
}
