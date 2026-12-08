package com.example.productmanager.user.dto;

import com.example.productmanager.user.enums.UserRole;
import com.example.productmanager.user.enums.UserStatus;

import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        UserRole role,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
