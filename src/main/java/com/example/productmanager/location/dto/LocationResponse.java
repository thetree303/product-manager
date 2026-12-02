package com.example.productmanager.location.dto;

import com.example.productmanager.location.entity.Location;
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
    public LocationResponse(Location location) {
        this(
                location.getId(),
                location.getCode(),
                location.getName(),
                location.getDescription(),
                location.getStatus(),
                location.getDefaultLocation(),
                location.getCreatedAt(),
                location.getUpdatedAt()
        );
    }
}
