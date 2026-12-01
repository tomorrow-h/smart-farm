package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.auth.LoginRequest;
import com.api.smartfarm.dto.request.auth.RegisterRequest;
import com.api.smartfarm.dto.request.user.CreateUserRequest;
import com.api.smartfarm.dto.request.user.UpdateUserRequest;
import com.api.smartfarm.dto.request.user.UpdateUserRoleRequest;
import com.api.smartfarm.dto.request.user.UpdateUserStatusRequest;
import com.api.smartfarm.dto.response.auth.LoginResponse;
import com.api.smartfarm.dto.response.user.UserManagementResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    LoginResponse login(LoginRequest loginRequestDTO);

    void register(RegisterRequest registerDTO);

    void logout(String refreshToken);

    Page<UserManagementResponse> getUsers(String keyword, Pageable pageable);

    UserManagementResponse getUserById(String userId);

    UserManagementResponse createUser(CreateUserRequest request);

    UserManagementResponse updateUser(String userId, UpdateUserRequest request);

    UserManagementResponse updateUserRole(
            String userId, UpdateUserRoleRequest request);

    UserManagementResponse updateUserStatus(
            String userId, UpdateUserStatusRequest request);

    void deleteUser(String userId);
}
