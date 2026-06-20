package com.relatosdepapel.users.dto;

public record TokenValidationResponse(
        boolean valid,
        String jwt,
        long expiresAt,
        UserProfileDto user
) {
    public static TokenValidationResponse invalid() {
        return new TokenValidationResponse(false, null, 0, null);
    }
}
