package com.taskmall.auth.dto;

public record AuthResponse(
        Long userId,
        String account,
        String role,
        String token,
        String tokenType,
        long expiresInSeconds
) {
}