package com.api.smartfarm.services.impl;

import com.api.smartfarm.controllers.DevicePowerController.PowerResponse;
import com.api.smartfarm.entities.DeviceFeed;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.enums.*;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.integrations.adafruit.AdafruitIoSubscriber;
import com.api.smartfarm.repositories.DeviceFeedRepository;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.services.DevicePowerService;
import com.api.smartfarm.services.PowerAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DevicePowerServiceImpl implements DevicePowerService {

    private final DeviceRepository devices;
    private final DeviceFeedRepository feeds;
    private final ObjectProvider<AdafruitIoSubscriber> subscriber;
    private final PowerAuditService powerAudit;

    @Override
    public PowerResponse setPower(
            String deviceId,
            Boolean on,
            User operator
    ) {
        return applyPower(deviceId, on, operator, false);
    }

    @Override
    public PowerResponse setScheduledPower(String deviceId, boolean on) {
        return applyPower(deviceId, on, null, true);
    }

    private PowerResponse applyPower(String deviceId, Boolean on, User operator, boolean scheduled) {
        if (on == null) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        var device = devices.findById(deviceId)
                .orElseThrow(() ->
                        new AppException(
                                ErrorCode.RESOURCE_NOT_FOUND,
                                "Device"
                        )
                );

        if (device.getDeviceType() != DeviceType.ACTUATOR ||
                (device.getStatus() == DeviceStatus.INACTIVE && (!scheduled || on))) {
            throw new AppException(ErrorCode.OPERATION_NOT_ALLOWED);
        }

        DeviceFeed output = findOutputFeed(deviceId);

        AdafruitIoSubscriber mqtt = subscriber.getIfAvailable();
        if (mqtt == null) {
            throw new AppException(
                    ErrorCode.EXTERNAL_SERVICE_ERROR,
                    "Adafruit is disabled"
            );
        }

        String command = (on ? PowerCommand.ON : PowerCommand.OFF)
                .mqttPayload();

        String feedKey = output.getAdafruitFeedKey();

        publishCommand(mqtt, deviceId, feedKey, command);

        boolean auditRecorded = recordAudit(
                operator,
                deviceId,
                feedKey,
                command
        );

        log.info(
                "Power command published: device={}, feed={}, command={}, auditRecorded={}",
                deviceId, feedKey, command, auditRecorded
        );

        DeviceState newState = on ? DeviceState.ON : DeviceState.OFF;

        device.setState(newState);
        devices.save(device);

        return new PowerResponse(feedKey, command, auditRecorded);
    }

    private DeviceFeed findOutputFeed(String deviceId) {
        List<DeviceFeed> outputs =
                feeds.findByDeviceIdOrderByAdafruitFeedKeyAsc(deviceId)
                        .stream()
                        .filter(feed ->
                                feed.getDirection() == DeviceDirection.OUTPUT
                        )
                        .toList();

        if (outputs.size() != 1) {
            log.warn(
                    "Device {} has {} OUTPUT feed mappings; expected exactly one",
                    deviceId, outputs.size()
            );

            throw new AppException(
                    ErrorCode.POWER_FEED_CONFIGURATION_INVALID
            );
        }

        return outputs.getFirst();
    }

    private void publishCommand(
            AdafruitIoSubscriber mqtt,
            String deviceId,
            String feedKey,
            String command
    ) {
        try {
            mqtt.publishCommand(feedKey, command);
        } catch (MqttException ex) {
            log.warn(
                    "MQTT power publish failed: device={}, feed={}",
                    deviceId, feedKey, ex
            );

            throw new AppException(
                    ErrorCode.EXTERNAL_SERVICE_ERROR,
                    "Adafruit MQTT publish failed"
            );
        }
    }

    private boolean recordAudit(
            User operator,
            String deviceId,
            String feedKey,
            String command
    ) {
        try {
            powerAudit.record(
                    operator == null ? null : operator.getId(),
                    deviceId,
                    feedKey,
                    command
            );

            return true;
        } catch (RuntimeException ex) {
            log.error(
                    "Power command published but user audit FAILED: device={}, feed={}, command={}",
                    deviceId, feedKey, command, ex
            );

            return false;
        }
    }
}
