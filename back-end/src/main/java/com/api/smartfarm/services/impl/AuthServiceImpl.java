package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.response.auth.TokenResponse;
import com.api.smartfarm.entities.RefreshToken;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.services.AuthService;
import com.api.smartfarm.services.JwtService;
import com.api.smartfarm.services.RefreshTokenService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    @Override
    public TokenResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenService.validateRefreshToken(refreshToken);
        User user = token.getUser();
        String roleName = user.getRole().getName().name();
        String newAccessToken = jwtService.generateToken(user.getId(), user.getUsername(), roleName);
        String newRefreshToken = refreshTokenService.generateRefreshToken(user);
        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }
}
