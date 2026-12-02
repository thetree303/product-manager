package com.example.productmanager.location.dto;

import com.example.productmanager.location.enums.LocationStatus;
import jakarta.validation.constraints.Size;

public record UpdateLocationRequest(
        @Size(max = 50)
        String code,

        String name,

        @Size(max = 2000)
        String description,

        LocationStatus status
) {
}
