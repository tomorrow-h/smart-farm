package com.api.smartfarm.observers.sensor;

import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.services.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class ThresholdObserver implements SensorReadingObserver {

    private final AlertService alertService;

    @Override
    @EventListener
    public void onSensorReadingCreated(SensorReadingCreatedEvent event) {

        alertService.evaluateThresholdReading(event);
    }
}
