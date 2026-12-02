package com.example.productmanager.inventory.service;

import com.example.productmanager.common.exception.DuplicateResourceException;
import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.inventory.dto.InventoryLevelResponse;
import com.example.productmanager.inventory.entity.InventoryItem;
import com.example.productmanager.inventory.entity.InventoryLevel;
import com.example.productmanager.inventory.mapper.InventoryLevelMapper;
import com.example.productmanager.inventory.repository.InventoryItemRepository;
import com.example.productmanager.inventory.repository.InventoryLevelRepository;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.location.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryLevelService {
    private final InventoryLevelRepository inventoryLevelRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final LocationRepository locationRepository;
    private final InventoryLevelMapper inventoryLevelMapper;

    @Transactional
    public InventoryLevelResponse connect(
            Long inventoryItemId,
            Long locationId
    ) {
        if (inventoryLevelRepository.existsByInventoryItemIdAndLocationId(inventoryItemId, locationId)) {
            throw new DuplicateResourceException("Inventory item already connected");
        }

        InventoryItem inventoryItem = inventoryItemRepository.findById(inventoryItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory Item not found"));
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new ResourceNotFoundException("Location Not Found"));

        return inventoryLevelMapper.toResponse(
                inventoryLevelRepository.save(new InventoryLevel(inventoryItem, location))
        );
    }

    @Transactional(readOnly = true)
    public Page<InventoryLevelResponse> getInventoryLevel(
            Pageable pageable,
            Long inventoryItemId,
            Long locationId
    ) {
        Page<InventoryLevel> page;

        if (locationId != null && inventoryItemId != null) {
            page = inventoryLevelRepository
                    .findByInventoryItemIdAndLocationId(inventoryItemId, locationId, pageable);
        } else if (locationId != null) {
            page = inventoryLevelRepository
                    .findByLocationId(locationId, pageable);
        } else if (inventoryItemId != null) {
            page = inventoryLevelRepository
                    .findByInventoryItemId(inventoryItemId, pageable);
        } else {
            page = inventoryLevelRepository
                    .findAll(pageable);
        }

        return page.map(inventoryLevelMapper::toResponse);
    }
}
