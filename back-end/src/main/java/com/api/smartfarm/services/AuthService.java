package com.api.smartfarm.services;

import com.api.smartfarm.dto.response.auth.TokenResponse;

public interface AuthService {
    TokenResponse refreshToken(String refreshToken);
}
