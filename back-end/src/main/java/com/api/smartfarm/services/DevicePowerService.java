package com.api.smartfarm.services;

import com.api.smartfarm.controllers.DevicePowerController;
import com.api.smartfarm.entities.User;

public interface DevicePowerService {
    DevicePowerController.PowerResponse setPower(String deviceId, Boolean on, User operator);
    DevicePowerController.PowerResponse setScheduledPower(String deviceId, boolean on);
}
