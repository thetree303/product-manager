package com.example.productmanager.location.mapper;

import com.example.productmanager.location.dto.LocationResponse;
import com.example.productmanager.location.entity.Location;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor()
public class LocationMapper {
    public LocationResponse toResponse(Location location) {
        return new LocationResponse(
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
