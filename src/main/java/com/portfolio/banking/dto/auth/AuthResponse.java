package com.portfolio.banking.dto.auth;

public record AuthResponse(
        String tokenType,
        String accessToken,
        Long userId,
        String fullName,
        String email
) {
}
