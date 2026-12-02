package com.example.productmanager.inventory.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record InventoryItemResponse(
        Long id,
        Long variantId,
        String variantSku,
        String variantName,
        BigDecimal variantPrice,
        Boolean tracked,
        BigDecimal costPrice,
        Instant createdAt,
        Instant updatedAt
) {
}
