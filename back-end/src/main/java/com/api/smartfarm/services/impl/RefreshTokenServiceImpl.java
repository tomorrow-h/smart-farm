package com.api.smartfarm.services.impl;

import com.api.smartfarm.common.constants.Constant;
import com.api.smartfarm.config.properties.JwtProperties;
import com.api.smartfarm.entities.RefreshToken;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.RefreshTokenRepository;
import com.api.smartfarm.services.RefreshTokenService;
import com.api.smartfarm.common.constants.MessageConstant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final int refreshTokenExpirationDays;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpirationDays = jwtProperties.refreshTokenExpirationDays();
    }

    @Override
    public String generateRefreshToken(User user){
        String newToken = UUID.randomUUID().toString();
        LocalDateTime newExpiry = LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM)).plusDays(refreshTokenExpirationDays);
        Optional<RefreshToken> oldRefreshToken = refreshTokenRepository.findByUser(user);
        if (oldRefreshToken.isPresent()) {
            RefreshToken rf = oldRefreshToken.get();
            rf.setToken(newToken);
            rf.setExpiredTime(newExpiry);
            rf.setUpdatedAt(LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM)));
            rf.setRevokedAt(null);
            rf.setRevoked(false);
            refreshTokenRepository.save(rf);
        } else {
            RefreshToken newRefreshToken = RefreshToken.builder()
                    .token(newToken)
                    .expiredTime(newExpiry)
                    .isRevoked(false)
                    .user(user)
                    .build();
            refreshTokenRepository.save(newRefreshToken);
        }
        return newToken;
    }

    @Override
    public RefreshToken findByRefreshTokenWithUser(String refreshToken) {
        return refreshTokenRepository.findByTokenWithUser(refreshToken)
                .orElseThrow(() -> {
                    log.error(MessageConstant.REFRESH_TOKEN_NOT_FOUND, refreshToken);
                    return new AppException(ErrorCode.INVALID_TOKEN);
                });
    }

    @Override
    public RefreshToken findByRefreshToken(String refreshToken) {
        return refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> {
                    log.error(MessageConstant.REFRESH_TOKEN_NOT_FOUND, refreshToken);
                    return new AppException(ErrorCode.INVALID_TOKEN);
                });
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken validateRefreshToken(String refreshToken) {
        RefreshToken token = findByRefreshTokenWithUser(refreshToken);
        if (token.isRevoked()) {
            log.error(MessageConstant.REFRESH_TOKEN_IS_REVOKED, refreshToken);
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
        if (token.getExpiredTime().isBefore(LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM)))) {
            log.error(MessageConstant.REFRESH_TOKEN_IS_EXPIRED, refreshToken);
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
        return token;
    }
}
