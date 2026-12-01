package com.api.smartfarm.services.impl;

import com.api.smartfarm.common.constants.Constant;
import com.api.smartfarm.dto.request.auth.LoginRequest;
import com.api.smartfarm.dto.request.auth.RegisterRequest;
import com.api.smartfarm.dto.request.user.CreateUserRequest;
import com.api.smartfarm.dto.request.user.UpdateUserRequest;
import com.api.smartfarm.dto.request.user.UpdateUserRoleRequest;
import com.api.smartfarm.dto.request.user.UpdateUserStatusRequest;
import com.api.smartfarm.dto.response.auth.LoginResponse;
import com.api.smartfarm.dto.response.user.UserManagementResponse;
import com.api.smartfarm.entities.RefreshToken;
import com.api.smartfarm.entities.Role;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.enums.RoleType;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.mappers.UserMapper;
import com.api.smartfarm.repositories.RoleRepository;
import com.api.smartfarm.repositories.UserRepository;
import com.api.smartfarm.services.JwtService;
import com.api.smartfarm.services.PasswordService;
import com.api.smartfarm.services.RefreshTokenService;
import com.api.smartfarm.services.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final PasswordService passwordService;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;

    @Override
    public LoginResponse login(LoginRequest loginRequestDTO) {
        User user = userRepository.findByUsername(loginRequestDTO.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));
        if (!passwordService.matches(loginRequestDTO.getPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }
        if (!user.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }
        String roleName = user.getRole().getName().name();
        String accessToken = jwtService.generateToken(user.getId(), user.getUsername(), roleName);
        String refreshToken = refreshTokenService.generateRefreshToken(user);
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userMapper.toDTO(user))
                .build();
    }

    @Override
    public void register(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new AppException(ErrorCode.RESOURCE_ALREADY_EXISTS, "Username");
        }

        String hashedPassword = passwordService.encryptPassword(registerRequest.getPassword());

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(hashedPassword);

        user.setFullName(registerRequest.getFullName());
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        user.setActive(true);

        Role role = roleRepository.findByName(RoleType.FARMER)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Role"));

        user.setRole(role);

        user.setCreatedAt(LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM)));
        user.setUpdatedAt(LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM)));

        userRepository.save(user);
    }

    @Override
    public void logout(String refreshToken) {
        RefreshToken rf = refreshTokenService.findByRefreshToken(refreshToken);
        rf.setRevoked(true);
        rf.setRevokedAt(LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM)));
        refreshTokenService.save(rf);
    }

    private User findUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new AppException(ErrorCode.RESOURCE_NOT_FOUND, "User"));
    }

    private Role findRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseThrow(() ->
                        new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Role"));
    }

    private UserManagementResponse toResponse(User user) {
        return UserManagementResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .active(user.isActive())
                .role(user.getRole() == null
                        ? null
                        : user.getRole().getName().name())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserManagementResponse> getUsers(
            String keyword, Pageable pageable) {

        Page<User> users;

        if (StringUtils.hasText(keyword)) {
            String search = keyword.trim();
            users = userRepository
                    .findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                            search, search, search, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }

        return users.map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserManagementResponse getUserById(String userId) {
        return toResponse(findUser(userId));
    }

    @Override
    public UserManagementResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS, "Username");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS, "Email");
        }

        RoleType roleType;
        try {
            roleType = RoleType.valueOf(
                    request.getRole().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new AppException(ErrorCode.INVALID_PARAMETER, "role");
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordService.encryptPassword(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail().trim());
        user.setPhone(request.getPhone());
        user.setActive(true);
        user.setRole(findRole(roleType));

        return toResponse(userRepository.save(user));
    }

    @Override
    public UserManagementResponse updateUser(
            String userId, UpdateUserRequest request) {

        User user = findUser(userId);

        if (userRepository.existsByEmailAndIdNot(
                request.getEmail().trim(), userId)) {
            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS, "Email");
        }

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail().trim());
        user.setPhone(request.getPhone());

        return toResponse(userRepository.save(user));
    }

    @Override
    public UserManagementResponse updateUserRole(
            String userId, UpdateUserRoleRequest request) {

        User user = findUser(userId);
        user.setRole(findRole(request.getRole()));

        return toResponse(userRepository.save(user));
    }

    @Override
    public UserManagementResponse updateUserStatus(
            String userId, UpdateUserStatusRequest request) {

        User user = findUser(userId);
        user.setActive(request.getActive());

        return toResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(String userId) {
        User user = findUser(userId);

        user.setActive(false);
        userRepository.save(user);
    }
}
