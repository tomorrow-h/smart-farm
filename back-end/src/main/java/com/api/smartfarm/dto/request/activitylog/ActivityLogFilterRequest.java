package com.api.smartfarm.dto.request.activitylog;

import com.api.smartfarm.dto.request.shared.DateRangeRequest;
import com.api.smartfarm.enums.ActivityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityLogFilterRequest {

    private String userId;

    private String deviceId;

    private ActivityType activityType;

    private String action;

    private DateRangeRequest dateRange;
}
