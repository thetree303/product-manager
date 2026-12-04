package com.example.productmanager.location.dto;

import com.example.productmanager.location.enums.LocationStatus;

import java.time.Instant;

public record LocationResponse(
        Long id,
        String code,
        String name,
        String description,
        LocationStatus status,
        Boolean defaultLocation,
        Instant createdAt,
        Instant updatedAt
) {
}
