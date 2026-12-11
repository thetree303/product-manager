package com.example.productmanager.inventory.mapper;

import com.example.productmanager.inventory.dto.InventoryAdjustmentResponse;
import com.example.productmanager.inventory.entity.InventoryAdjustment;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class InventoryAdjustmentMapper {
    public InventoryAdjustmentResponse toResponse(InventoryAdjustment adjustment) {
        return new InventoryAdjustmentResponse(
                adjustment.getId(),
                adjustment.getInventoryItem().getId(),
                adjustment.getInventoryItem().getVariant().getId(),
                adjustment.getInventoryItem().getVariant().getSku(),
                adjustment.getInventoryItem().getVariant().getName(),
                adjustment.getLocation().getId(),
                adjustment.getLocation().getCode(),
                adjustment.getLocation().getName(),
                adjustment.getActor().getId(),
                adjustment.getActor().getUsername(),
                adjustment.getRequestId(),
                adjustment.getDelta(),
                adjustment.getOnHandAfter(),
                adjustment.getReason(),
                adjustment.getNote(),
                adjustment.getCreatedAt()
        );
    }
}
