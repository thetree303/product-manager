package com.example.productmanager.inventory.service;

import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.inventory.dto.InventoryItemResponse;
import com.example.productmanager.inventory.dto.UpdateInventoryItemRequest;
import com.example.productmanager.inventory.entity.InventoryItem;
import com.example.productmanager.inventory.entity.InventoryLevel;
import com.example.productmanager.inventory.mapper.InventoryItemMapper;
import com.example.productmanager.inventory.repository.InventoryItemRepository;
import com.example.productmanager.inventory.repository.InventoryLevelRepository;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.product.entity.Variant;
import com.example.productmanager.product.enums.ProductStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class InventoryItemService {
    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryLevelRepository inventoryLevelRepository;

    private final InventoryItemMapper inventoryItemMapper;

    @Transactional
    public InventoryItem create(
            Variant variant,
            boolean tracked,
            BigDecimal costPrice,
            Location defaultLocation
    ) {
        InventoryItem inventoryItem = new InventoryItem(
                variant,
                tracked,
                costPrice
        );
        InventoryItem savedInventoryItem = inventoryItemRepository.save(inventoryItem);

        if (!ProductStatus.ARCHIVED.equals(variant.getProduct().getStatus())
                && tracked && defaultLocation != null) {
            // connect inventory to location
            inventoryLevelRepository.save(
                    new InventoryLevel(savedInventoryItem, defaultLocation)
            );
        }

        return savedInventoryItem;
    }

    @Transactional()
    public InventoryItemResponse update(Long id, UpdateInventoryItemRequest req) {
        InventoryItem inventoryItem = inventoryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory Item not found"));

        inventoryItem.update(
                req.tracked(),
                req.costPrice()
        );
        inventoryItemRepository.flush();
        return inventoryItemMapper.toResponse(inventoryItem);
    }
}
