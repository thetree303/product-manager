package com.example.productmanager.inventory.mapper;

import com.example.productmanager.inventory.dto.InventoryItemResponse;
import com.example.productmanager.inventory.entity.InventoryItem;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class InventoryItemMapper {
    public InventoryItemResponse toResponse(InventoryItem item) {
        return new InventoryItemResponse(
                item.getId(),
                item.getVariant().getId(),
                item.getVariant().getSku(),
                item.getVariant().getName(),
                item.getVariant().getPrice(),
                item.isTracked(),
                item.getCostPrice(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
