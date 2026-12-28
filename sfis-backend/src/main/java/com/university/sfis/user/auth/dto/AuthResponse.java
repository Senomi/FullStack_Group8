package com.university.sfis.user.auth.dto;

import com.university.sfis.user.account.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserResponse user) {
}
