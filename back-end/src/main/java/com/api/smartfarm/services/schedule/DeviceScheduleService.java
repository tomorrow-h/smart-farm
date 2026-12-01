package com.api.smartfarm.services.schedule;

import com.api.smartfarm.common.utils.Util;
import com.api.smartfarm.dto.request.schedule.DeviceScheduleRequest;
import com.api.smartfarm.dto.response.schedule.DeviceScheduleResponse;
import com.api.smartfarm.entities.*;
import com.api.smartfarm.enums.*;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceScheduleService {
    private final DeviceScheduleRepository schedules;
    private final DeviceScheduleStateRepository states;
    private final DeviceRepository devices;
    private final DeviceFeedRepository feeds;
    private final Clock deviceScheduleClock;

    @Transactional(readOnly = true)
    public List<DeviceScheduleResponse> list(String deviceId) {
        return (deviceId == null ? schedules.findAllByOrderByCreatedAtDesc() :
                schedules.findByDevice_IdOrderByCreatedAtDesc(deviceId)).stream().map(this::response).toList();
    }

    public DeviceScheduleResponse create(DeviceScheduleRequest request) {
        Device device = validate(request);
        states.initialize("SCS" + Util.randomAlphaNumber(8), device.getId());
        states.lockByDeviceId(device.getId()).orElseThrow();
        DeviceSchedule schedule = new DeviceSchedule();
        schedule.setDevice(device);
        apply(schedule, request);
        return response(schedules.saveAndFlush(schedule));
    }

    public DeviceScheduleResponse update(String id, DeviceScheduleRequest request) {
        DeviceSchedule schedule = find(id);
        // Moving a running schedule to another device could leave its old device on.
        if (!schedule.getDevice().getId().equals(request.deviceId())) throw new AppException(ErrorCode.VALIDATION_ERROR);
        states.lockByDeviceId(schedule.getDevice().getId()).orElseThrow();
        validate(request);
        apply(schedule, request);
        return response(schedules.saveAndFlush(schedule));
    }

    public DeviceScheduleResponse status(String id, boolean enabled) {
        DeviceSchedule schedule = find(id);
        states.lockByDeviceId(schedule.getDevice().getId()).orElseThrow();
        if (enabled) validateDevice(schedule.getDevice(), true);
        schedule.setEnabled(enabled);
        return response(schedules.saveAndFlush(schedule));
    }

    public void delete(String id) {
        DeviceSchedule schedule = find(id);
        states.lockByDeviceId(schedule.getDevice().getId()).orElseThrow();
        schedules.delete(schedule);
        // Keep command state: the next tick must send OFF if this was the last active schedule.
    }

    private DeviceSchedule find(String id) {
        return schedules.findById(id).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Device schedule"));
    }

    private Device validate(DeviceScheduleRequest request) {
        if (request.startTime().equals(request.endTime()) ||
                request.startTime().getSecond() != 0 || request.endTime().getSecond() != 0 ||
                request.startTime().getNano() != 0 || request.endTime().getNano() != 0) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }
        Device device = devices.findById(request.deviceId()).orElseThrow(() ->
                new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Device"));
        validateDevice(device, request.enabled());
        return device;
    }

    private void validateDevice(Device device, boolean enabled) {
        if (device.getDeviceType() != DeviceType.ACTUATOR || (enabled && device.getStatus() == DeviceStatus.INACTIVE)) {
            throw new AppException(ErrorCode.OPERATION_NOT_ALLOWED);
        }
        if (enabled && feeds.findByDeviceIdOrderByAdafruitFeedKeyAsc(device.getId()).stream()
                .filter(feed -> feed.getDirection() == DeviceDirection.OUTPUT).count() != 1) {
            throw new AppException(ErrorCode.POWER_FEED_CONFIGURATION_INVALID);
        }
    }

    private void apply(DeviceSchedule schedule, DeviceScheduleRequest request) {
        schedule.setName(request.name().trim());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setDaysOfWeek(new HashSet<>(request.daysOfWeek()));
        schedule.setEnabled(request.enabled());
    }

    private DeviceScheduleResponse response(DeviceSchedule schedule) {
        DeviceScheduleState state = states.findByDevice_Id(schedule.getDevice().getId()).orElse(null);
        boolean activeNow = schedule.isEnabled() && schedule.getDevice().getStatus() != DeviceStatus.INACTIVE &&
                ScheduleWindow.contains(LocalDateTime.now(deviceScheduleClock), schedule.getStartTime(), schedule.getEndTime(), schedule.getDaysOfWeek());
        return new DeviceScheduleResponse(schedule.getId(), schedule.getName(), schedule.getDevice().getId(), schedule.getDevice().getName(),
                schedule.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")), schedule.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                Set.copyOf(schedule.getDaysOfWeek()), schedule.isEnabled(), deviceScheduleClock.getZone().getId(), activeNow,
                state == null || state.getLastCommandAt() == null ? null : state.isLastCommandOn(),
                state == null ? null : state.getLastCommandAt(), state == null ? null : state.getLastError(),
                schedule.getCreatedAt(), schedule.getUpdatedAt());
    }

}
