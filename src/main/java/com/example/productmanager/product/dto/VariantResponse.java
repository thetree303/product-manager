package com.example.productmanager.product.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record VariantResponse(
        Long id,
        Long inventoryItemId,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Instant createdAt,
        Instant updatedAt
) {
}
