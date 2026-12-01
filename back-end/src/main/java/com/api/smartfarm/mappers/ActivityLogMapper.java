
package com.api.smartfarm.mappers;

import com.api.smartfarm.dto.response.activitylog.ActivityLogResponse;
import com.api.smartfarm.dto.response.device.DeviceSummaryResponse;
import com.api.smartfarm.dto.response.user.UserSummaryResponse;
import com.api.smartfarm.entities.ActivityLog;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ActivityLogMapper {

    @Mapping(target = "user", source = "user")
    @Mapping(target = "device", source = "device")
    ActivityLogResponse toResponse(ActivityLog activityLog);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "fullName", source = "fullName")
    UserSummaryResponse toUserSummary(User user);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "code", source = "deviceCode")
    @Mapping(target = "type", source = "deviceType")
    DeviceSummaryResponse toDeviceSummary(Device device);
}
