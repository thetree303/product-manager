package com.example.productmanager.auth.dto;

public record AuthResult(
        LoginResponse response,
        String rawRefreshToken
) {
}
