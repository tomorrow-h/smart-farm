package com.api.smartfarm.services.schedule;

import com.api.smartfarm.dto.request.schedule.DeviceScheduleRequest;
import com.api.smartfarm.entities.*;
import com.api.smartfarm.enums.*;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeviceScheduleServiceTest {
    private final DeviceScheduleRepository schedules = mock(DeviceScheduleRepository.class);
    private final DeviceScheduleStateRepository states = mock(DeviceScheduleStateRepository.class);
    private final DeviceRepository devices = mock(DeviceRepository.class);
    private final DeviceFeedRepository feeds = mock(DeviceFeedRepository.class);
    private final DeviceScheduleService service = new DeviceScheduleService(schedules, states, devices, feeds,
            Clock.fixed(Instant.parse("2026-11-15T23:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh")));
    private DeviceScheduleRequest request(String start, String end) {
        return new DeviceScheduleRequest("Morning", "d1", LocalTime.parse(start), LocalTime.parse(end), Set.of(1), true);
    }
    @Test void rejectsEqualTimesBeforePersisting() {
        assertThrows(AppException.class, () -> service.create(request("06:00", "06:00")));
        verifyNoInteractions(devices, schedules, states);
    }
    @Test void rejectsSensorsAndMissingOrAmbiguousOutputFeeds() {
        Device device = new Device(); device.setId("d1"); device.setStatus(DeviceStatus.ONLINE); device.setDeviceType(DeviceType.SENSOR);
        when(devices.findById("d1")).thenReturn(Optional.of(device));
        assertThrows(AppException.class, () -> service.create(request("06:00", "06:15")));
        device.setDeviceType(DeviceType.ACTUATOR);
        when(feeds.findByDeviceIdOrderByAdafruitFeedKeyAsc("d1")).thenReturn(List.of());
        assertThrows(AppException.class, () -> service.create(request("06:00", "06:15")));
        DeviceFeed feed = new DeviceFeed(); feed.setDirection(DeviceDirection.OUTPUT);
        when(feeds.findByDeviceIdOrderByAdafruitFeedKeyAsc("d1")).thenReturn(List.of(feed, feed));
        assertThrows(AppException.class, () -> service.create(request("06:00", "06:15")));
        verifyNoInteractions(schedules, states);
    }
    @Test void refusesChangingTheDeviceOfAnExistingSchedule() {
        Device old = new Device(); old.setId("old");
        DeviceSchedule schedule = new DeviceSchedule(); schedule.setDevice(old);
        when(schedules.findById("s1")).thenReturn(Optional.of(schedule));
        assertThrows(AppException.class, () -> service.update("s1", request("06:00", "06:15")));
        verifyNoInteractions(states);
    }
}
