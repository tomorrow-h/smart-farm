package com.api.smartfarm.events;

public record AlertCreatedEvent(
        String alertId,
        String deviceId,
        String gardenId,
        String message
) {
}