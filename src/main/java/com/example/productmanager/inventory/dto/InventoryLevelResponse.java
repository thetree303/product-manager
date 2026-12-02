package com.example.productmanager.inventory.dto;

import java.time.Instant;

public record InventoryLevelResponse(
        Long id,
        Long inventoryItemId,
        String variantSku,
        String variantName,
        Long locationId,
        String locationCode,
        String locationName,
        Long onHand,
        Long available,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {
}
