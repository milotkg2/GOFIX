package com.gofix.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
