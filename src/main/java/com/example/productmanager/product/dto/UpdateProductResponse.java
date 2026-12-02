package com.example.productmanager.product.dto;

import com.example.productmanager.product.enums.ProductStatus;

import java.time.Instant;

public record UpdateProductResponse(
        Long id,
        String name,
        String description,
        ProductStatus status,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {
}
