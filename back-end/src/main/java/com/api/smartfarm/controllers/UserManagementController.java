package com.api.smartfarm.controllers;

import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.dto.request.user.CreateUserRequest;
import com.api.smartfarm.dto.request.user.UpdateUserRequest;
import com.api.smartfarm.dto.request.user.UpdateUserRoleRequest;
import com.api.smartfarm.dto.request.user.UpdateUserStatusRequest;
import com.api.smartfarm.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserManagementController {

    private final UserService userManagementService;

    @GetMapping
    public ApiResponse getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        if (page < 0 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "page must be >= 0 and pageSize must be between 1 and 100");
        }

        var pageable = PageRequest.of(
                page,
                pageSize,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        return ApiResponse.ok(
                "Users retrieved successfully",
                userManagementService.getUsers(keyword, pageable));
    }

    @GetMapping("/{userId}")
    public ApiResponse getUserById(@PathVariable String userId) {
        return ApiResponse.ok(
                "User retrieved successfully",
                userManagementService.getUserById(userId));
    }

    @PostMapping
    public ApiResponse createUser(
            @Valid @RequestBody CreateUserRequest request) {

        return ApiResponse.created(
                "User created successfully",
                userManagementService.createUser(request));
    }

    @PutMapping("/{userId}")
    public ApiResponse updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRequest request) {

        return ApiResponse.ok(
                "User updated successfully",
                userManagementService.updateUser(userId, request));
    }

    @PatchMapping("/{userId}/role")
    public ApiResponse updateUserRole(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRoleRequest request) {

        return ApiResponse.ok(
                "User role updated successfully",
                userManagementService.updateUserRole(userId, request));
    }

    @PatchMapping("/{userId}/status")
    public ApiResponse updateUserStatus(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {

        return ApiResponse.ok(
                "User status updated successfully",
                userManagementService.updateUserStatus(userId, request));
    }

    @DeleteMapping("/{userId}")
    public ApiResponse deleteUser(@PathVariable String userId) {
        userManagementService.deleteUser(userId);

        return ApiResponse.ok("User deactivated successfully");
    }
}