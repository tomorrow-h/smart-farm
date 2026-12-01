package com.api.smartfarm.services;

import com.api.smartfarm.entities.Role;
import com.api.smartfarm.enums.RoleType;

import java.util.Optional;

public interface RoleService {
    Optional<Role> getByType(RoleType roleType);
}
