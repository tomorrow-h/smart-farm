package com.api.smartfarm.services.impl;

import com.api.smartfarm.entities.ActivityLog;
import com.api.smartfarm.enums.ActivityType;
import com.api.smartfarm.repositories.ActivityLogRepository;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.repositories.UserRepository;
import com.api.smartfarm.services.PowerAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PowerAuditServiceImpl implements PowerAuditService {
    private final ActivityLogRepository activityLogs;
    private final DeviceRepository devices;
    private final UserRepository users;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String userId, String deviceId, String feedKey, String command) {
        ActivityLog entry = ActivityLog.builder()
                .user(userId == null ? null : users.getReferenceById(userId))
                .device(devices.getReferenceById(deviceId))
                .activityType(ActivityType.DEVICE_CONTROL)
                .action("POWER_" + command)
                .description((userId == null ? "System automation: " : "") + "Published " + command + " to MQTT feed " + feedKey
                        + "; hardware state not confirmed")
                .build();
        activityLogs.saveAndFlush(entry);
    }
}
