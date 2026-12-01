package com.api.smartfarm.enums;

public enum PowerCommand {
    ON("ON"),
    OFF("OFF");
    private final String mqttPayload;

    PowerCommand(String mqttPayload) {
        this.mqttPayload = mqttPayload;
    }

    public String mqttPayload() {
        return mqttPayload;
    }
}