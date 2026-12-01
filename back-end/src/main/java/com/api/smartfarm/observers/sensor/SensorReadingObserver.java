package com.api.smartfarm.observers.sensor;

import com.api.smartfarm.events.SensorReadingCreatedEvent;

public interface SensorReadingObserver {

    void onSensorReadingCreated(
            SensorReadingCreatedEvent event
    );
}
