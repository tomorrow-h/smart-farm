package com.api.smartfarm.controllers;

import com.api.smartfarm.common.constants.SecurityConstant;
import com.api.smartfarm.common.utils.ApiResponse;
import com.api.smartfarm.common.constants.MessageConstant;
import com.api.smartfarm.dto.request.auth.LoginRequest;
import com.api.smartfarm.dto.request.auth.RegisterRequest;
import com.api.smartfarm.dto.response.auth.LoginResponse;
import com.api.smartfarm.dto.response.auth.TokenResponse;

import com.api.smartfarm.services.AuthService;
import com.api.smartfarm.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "APIs to handle authentication features")
public class AuthController {
    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login", description = "API allows user to login using email and password")
    public ApiResponse login(@RequestBody LoginRequest loginDTO) {
        LoginResponse authenticationDTO = userService.login(loginDTO);
        return ApiResponse.ok(MessageConstant.LOGIN_SUCCESS, authenticationDTO);
    }

    @PostMapping("/register")
    public ApiResponse register(@Valid @RequestBody RegisterRequest registerDTO) {
        userService.register(registerDTO);
        return ApiResponse.ok(MessageConstant.REGISTER_SUCCESS);
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh Token", description = "Generate new access token using refresh token")
    public ApiResponse refreshToken(@RequestHeader(SecurityConstant.REFRESH_TOKEN) String refreshToken) {
        TokenResponse tokenDTO = authService.refreshToken(refreshToken);
        return ApiResponse.ok(MessageConstant.TOKEN_REFRESH_SUCCESS, tokenDTO);
    }

    @PostMapping("/logout")
    public ApiResponse logout(@RequestHeader("Refresh-Token") String refreshToken) {
        userService.logout(refreshToken);
        return ApiResponse.ok(MessageConstant.LOGOUT_SUCCESS);
    }
}
