package com.api.smartfarm.services.impl;

import com.api.smartfarm.config.properties.JwtProperties;
import com.api.smartfarm.services.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
@Slf4j
public class JwtServiceImpl implements JwtService {
    private final SecretKey key;
    private final long expiration;

    public JwtServiceImpl(JwtProperties jwtProperties) {
        this.key = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
        this.expiration = jwtProperties.expiration();
    }

    @Override
    public String generateToken(String id, String username, String role) {
        return Jwts.builder()
                .subject(id)
                .claim("username", username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    @Override
    public String getToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    @Override
    public boolean validateToken(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Fail to validate token: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Override
    public String extractId(String token) {
        return extractClaims(token).getSubject();
    }

    @Override
    public String extractRole(String token) {
        return extractClaims(token)
                .get("role", String.class);
    }

    @Override
    public String extractUsername(String token) {
        return extractClaims(token).get("username", String.class);
    }
}
