package com.api.smartfarm.dto.request.user;

import com.api.smartfarm.enums.RoleType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserRoleRequest {
    @NotNull
    private RoleType role;
}