package com.api.smartfarm.controllers;

import com.api.smartfarm.common.constants.MessageConstant;
import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.activitylog.ActivityLogFilterRequest;
import com.api.smartfarm.dto.request.shared.SearchRequest;
import com.api.smartfarm.services.ActivityLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activity-logs")
@RequiredArgsConstructor
@Tag(name = "Activity Log", description = "APIs to handle Activity Log features")
public class ActivityLogController {
    private final ActivityLogService activityLogService;

    @PostMapping("/search")
    public ApiResponse search(
            @Valid @RequestBody SearchRequest<ActivityLogFilterRequest> request
    ) {
        return ApiResponse.ok(
                MessageConstant.RETRIEVED_DATA_SUCCESS,
                activityLogService.search(request)
        );
    }
}
