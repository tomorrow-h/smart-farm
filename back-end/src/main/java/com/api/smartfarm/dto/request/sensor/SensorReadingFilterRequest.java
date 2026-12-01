package com.api.smartfarm.dto.request.sensor;

import com.api.smartfarm.dto.request.shared.DateRangeRequest;
import com.api.smartfarm.enums.Parameter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorReadingFilterRequest {

    private String deviceId;

    private String gardenId;

    private Parameter parameter;

    private DateRangeRequest dateRange;
}