package com.example.productmanager.user.dto;

import java.time.Instant;

public record CustomerResponse(
        Long id,
        Long userId,
        String username,
        String fullName,
        String phone,
        String email,
        String address,
        Instant createdAt,
        Instant updatedAt
) {
}
