package com.api.smartfarm.observers.sensor;

import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.services.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ActivityLogObserver implements SensorReadingObserver {

    private final ActivityLogService activityLogService;

    @Override
    @EventListener
    public void onSensorReadingCreated(
            SensorReadingCreatedEvent event
    ) {
        activityLogService.createSensorReadingLog(event);
    }
}