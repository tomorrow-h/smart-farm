package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.sensor.SensorReadingFilterRequest;
import com.api.smartfarm.dto.request.sensor.SensorReadingRequest;
import com.api.smartfarm.dto.request.shared.SearchRequest;
import com.api.smartfarm.dto.response.sensor.SensorReadingResponse;
import com.api.smartfarm.enums.Parameter;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;

public interface SensorReadingService {
    SensorReadingResponse create(SensorReadingRequest sensorReadingRequest);

    Page<SensorReadingResponse> search(
            SearchRequest<SensorReadingFilterRequest> request
    );

    List<SensorReadingResponse> getLatestReadings();

    List<SensorReadingResponse> getLatestReadingsByGarden(
            String gardenId
    );

    List<SensorReadingResponse> getChartData(
            String deviceId,
            Parameter parameter,
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    SensorReadingResponse getLatestByDevice(String deviceId);
}
