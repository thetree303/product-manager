package com.example.productmanager.auth.dto;

import com.example.productmanager.user.entity.User;

public record RotateRefreshTokenResponse(
        User user,
        String rawToken
) {
}
