package com.api.smartfarm.services.impl;

import com.api.smartfarm.enums.RoleType;
import com.api.smartfarm.repositories.RoleRepository;
import com.api.smartfarm.services.RoleService;
import com.api.smartfarm.entities.Role;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;

    @Override
    public Optional<Role> getByType(RoleType roleType) {
        return roleRepository.findByName(roleType);
    }
}
