package com.example.productmanager.inventory.dto;

import com.example.productmanager.inventory.enums.InventoryAdjustmentReason;

import java.time.Instant;

public record InventoryAdjustmentResponse(
        Long id,
        Long inventoryItemId,
        Long inventoryItemVariantId,
        String inventoryItemVariantSku,
        String inventoryItemVariantName,
        Long locationId,
        String locationCode,
        String locationName,
        Long actorId,
        String actorUsername,
        String requestId,
        Long delta,
        Long onHandAfter,
        InventoryAdjustmentReason reason,
        String note,
        Instant createdAt
) {
}
