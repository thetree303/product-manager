package com.example.productmanager.inventory.mapper;

import com.example.productmanager.inventory.dto.InventoryLevelResponse;
import com.example.productmanager.inventory.entity.InventoryLevel;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class InventoryLevelMapper {
    public InventoryLevelResponse toResponse(InventoryLevel inventoryLevel) {
        return new InventoryLevelResponse(
                inventoryLevel.getId(),
                inventoryLevel.getInventoryItem().getId(),
                inventoryLevel.getInventoryItem().getVariant().getSku(),
                inventoryLevel.getInventoryItem().getVariant().getName(),
                inventoryLevel.getLocation().getId(),
                inventoryLevel.getLocation().getCode(),
                inventoryLevel.getLocation().getName(),
                inventoryLevel.getOnHand(),
                inventoryLevel.getAvailable(),
                inventoryLevel.getCreatedAt(),
                inventoryLevel.getUpdatedAt(),
                inventoryLevel.getVersion()
        );
    }
}
