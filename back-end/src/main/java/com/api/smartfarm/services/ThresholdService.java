package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.threshold.CreateThresholdRequest;
import com.api.smartfarm.dto.request.threshold.UpdateThresholdRequest;
import com.api.smartfarm.dto.request.threshold.UpdateThresholdStatusRequest;
import com.api.smartfarm.dto.response.threshold.ThresholdResponse;
import com.api.smartfarm.entities.Threshold;
import com.api.smartfarm.enums.Parameter;

import java.util.List;

public interface ThresholdService {
    Threshold findByDeviceAndParameter(String deviceId, Parameter parameter);
    List<ThresholdResponse> getThresholds(String deviceId);

    ThresholdResponse getThresholdById(String thresholdId);

    ThresholdResponse createThreshold(CreateThresholdRequest request);

    ThresholdResponse updateThreshold(
            String thresholdId,
            UpdateThresholdRequest request
    );

    ThresholdResponse updateThresholdStatus(
            String thresholdId,
            UpdateThresholdStatusRequest request
    );
}
