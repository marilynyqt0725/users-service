package com.relatosdepapel.users.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserProfileDto user
) {
}
