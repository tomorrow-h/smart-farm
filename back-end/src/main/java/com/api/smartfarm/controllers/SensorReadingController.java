package com.api.smartfarm.controllers;

import com.api.smartfarm.common.constants.MessageConstant;
import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.sensor.SensorReadingFilterRequest;
import com.api.smartfarm.dto.request.sensor.SensorReadingRequest;
import com.api.smartfarm.dto.request.shared.SearchRequest;
import com.api.smartfarm.dto.response.sensor.SensorReadingResponse;
import com.api.smartfarm.enums.Parameter;
import com.api.smartfarm.services.SensorReadingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/sensor-reading")
@RequiredArgsConstructor
@Tag(name = "SensorReading", description = "APIs to handle sensor data reading features")
public class SensorReadingController {
    private final SensorReadingService sensorReadingService;

    @PostMapping
    public ApiResponse create(@Valid @RequestBody SensorReadingRequest sensorReadingRequest) {
        SensorReadingResponse sensorReadingResponse = sensorReadingService.create(sensorReadingRequest);
        return ApiResponse.ok(MessageConstant.SENSOR_READING_CREATED_SUCCESS, sensorReadingResponse);
    }

    @PostMapping("/search")
    public ApiResponse search(
            @Valid @RequestBody
            SearchRequest<SensorReadingFilterRequest> request
    ) {
        Page<SensorReadingResponse> sensorReadingResponses = sensorReadingService.search(request);
        return ApiResponse.ok(MessageConstant.SENSOR_READING_RETRIEVED_SUCCESS,sensorReadingResponses);
    }

    @GetMapping("/latest")
    public ApiResponse getLatestReadings() {
        List<SensorReadingResponse> readings =
                sensorReadingService.getLatestReadings();

        return ApiResponse.ok(
                MessageConstant.LATEST_SENSOR_READING_RETRIEVED_SUCCESS,
                readings
        );
    }

    @GetMapping("/latest/garden/{gardenId}")
    public ApiResponse getLatestReadingsByGarden(
            @PathVariable String gardenId
    ) {
        List<SensorReadingResponse> readings =
                sensorReadingService.getLatestReadingsByGarden(gardenId);

        return ApiResponse.ok(
                MessageConstant.LATEST_SENSOR_GARDEN_RETRIEVED_SUCCESS,
                readings
        );
    }

    @GetMapping("/chart")
    public ApiResponse getChartData(
            @RequestParam String deviceId,
            @RequestParam Parameter parameter,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate
    ) {
        List<SensorReadingResponse> data =
                sensorReadingService.getChartData(
                        deviceId,
                        parameter,
                        startDate,
                        endDate
                );

        return ApiResponse.ok(
                "Sensor chart data retrieved successfully",
                data
        );
    }

    @GetMapping("/devices/{deviceId}/latest")
    public ApiResponse getLatestByDevice(
            @PathVariable String deviceId
    ) {
        SensorReadingResponse response =
                sensorReadingService.getLatestByDevice(deviceId);

        return ApiResponse.ok(
                response == null
                        ? "No sensor readings published yet"
                        : "Latest sensor reading retrieved successfully",
                response
        );
    }
}