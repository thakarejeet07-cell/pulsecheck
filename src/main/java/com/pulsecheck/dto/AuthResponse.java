package com.pulsecheck.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}
