package com.api.smartfarm.mappers;

import com.api.smartfarm.dto.request.auth.RegisterRequest;
import com.api.smartfarm.dto.response.auth.UserResponse;
import com.api.smartfarm.entities.Role;
import com.api.smartfarm.entities.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = RoleMapper.class)
public interface UserMapper {
    UserResponse toDTO(User user);

    default User mapRegisterDtoToEntity(RegisterRequest registerRequest, Role role) {
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setFullName(registerRequest.getFullName());
        user.setPassword(registerRequest.getPassword());
        user.setPhone(registerRequest.getPhone());
        user.setActive(true);
        if (role != null) {
            user.setRole(role);
        }
        return user;
    }
}
