package com.api.smartfarm.services;

import com.api.smartfarm.entities.RefreshToken;
import com.api.smartfarm.entities.User;

public interface RefreshTokenService {
    String generateRefreshToken(User user);

    RefreshToken findByRefreshToken(String refreshToken);

    RefreshToken save(RefreshToken refreshToken);

    RefreshToken validateRefreshToken(String refreshToken);

    RefreshToken findByRefreshTokenWithUser(String refreshToken);
}
