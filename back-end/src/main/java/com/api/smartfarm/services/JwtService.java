package com.api.smartfarm.services;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

public interface JwtService {
    String generateToken(String id, String username, String role);
    String getToken(HttpServletRequest request);
    Claims extractClaims(String token);
    boolean validateToken(String token);
    String extractId(String token);
    String extractRole(String token);
    String extractUsername(String token);
}
