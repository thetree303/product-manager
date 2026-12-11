package com.example.productmanager.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        Long expiresIn
) {
}
