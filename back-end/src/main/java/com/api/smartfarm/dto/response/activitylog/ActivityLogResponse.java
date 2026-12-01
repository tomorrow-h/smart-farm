package com.api.smartfarm.dto.response.activitylog;

import com.api.smartfarm.dto.response.device.DeviceSummaryResponse;
import com.api.smartfarm.dto.response.user.UserSummaryResponse;
import com.api.smartfarm.enums.ActivityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityLogResponse {

    private String id;

    private UserSummaryResponse user;

    private DeviceSummaryResponse device;

    private ActivityType activityType;

    private String action;

    private String description;

    private String metadata;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
