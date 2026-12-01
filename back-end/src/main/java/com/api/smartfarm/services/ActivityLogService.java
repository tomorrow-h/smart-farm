package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.activitylog.ActivityLogFilterRequest;
import com.api.smartfarm.dto.request.shared.SearchRequest;
import com.api.smartfarm.dto.response.activitylog.ActivityLogResponse;
import com.api.smartfarm.entities.ActivityLog;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import org.springframework.data.domain.Page;

public interface ActivityLogService {
    ActivityLog createSensorReadingLog(SensorReadingCreatedEvent event);
    Page<ActivityLogResponse> search(SearchRequest<ActivityLogFilterRequest> request);
}
