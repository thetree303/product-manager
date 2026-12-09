package com.example.productmanager.auth.dto;

import com.example.productmanager.user.enums.UserRole;

import java.time.Instant;

public record AccessTokenClaims(
        Long userId,
        String username,
        UserRole role,
        String tokenId,
        Instant expiresAt
) {
}
