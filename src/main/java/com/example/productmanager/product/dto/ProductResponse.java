package com.example.productmanager.product.dto;

import com.example.productmanager.product.enums.ProductStatus;

import java.time.Instant;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String description,
        ProductStatus status,
        List<VariantResponse> variants,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {

}
