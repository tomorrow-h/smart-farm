package com.api.smartfarm.mappers;

import com.api.smartfarm.entities.Role;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    /**
     * Converts a Role entity to its capitalized name representation.
     * Used in ProfileMapper when mapping user.role to DTO role.
     *
     * @param role role entity
     * @return role name such as User/Admin
     */
    default String toRoleName(Role role) {
        if (role == null || role.getName() == null) {
            return null;
        }
        return role.getName().getValue();
    }
}