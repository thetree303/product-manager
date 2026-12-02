package com.example.productmanager.inventory.service;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.common.exception.DuplicateResourceException;
import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.inventory.dto.InventoryAdjustmentRequest;
import com.example.productmanager.inventory.dto.InventoryAdjustmentResponse;
import com.example.productmanager.inventory.entity.InventoryAdjustment;
import com.example.productmanager.inventory.entity.InventoryItem;
import com.example.productmanager.inventory.entity.InventoryLevel;
import com.example.productmanager.inventory.mapper.InventoryAdjustmentMapper;
import com.example.productmanager.inventory.repository.InventoryAdjustmentRepository;
import com.example.productmanager.inventory.repository.InventoryItemRepository;
import com.example.productmanager.inventory.repository.InventoryLevelRepository;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.location.enums.LocationStatus;
import com.example.productmanager.location.repository.LocationRepository;
import com.example.productmanager.product.enums.ProductStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryAdjustmentService {
    private final InventoryItemRepository inventoryItemRepository;
    private final LocationRepository locationRepository;
    private final InventoryLevelRepository inventoryLevelRepository;
    private final InventoryAdjustmentRepository inventoryAdjustmentRepository;

    private final InventoryAdjustmentMapper inventoryAdjustmentMapper;

    @Transactional
    public InventoryAdjustmentResponse create(InventoryAdjustmentRequest req) {
        if (inventoryAdjustmentRepository.existsByRequestId(req.requestId())) {
            throw new DuplicateResourceException("Request ID already exists");
        }

        InventoryItem inventoryItem = inventoryItemRepository.findById(req.inventoryItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory Item not found"));
        Location location = locationRepository.findById(req.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        if (ProductStatus.ARCHIVED.equals(inventoryItem.getVariant().getProduct().getStatus())) {
            throw new BusinessException("Cannot export/import archived product");
        }

        if (LocationStatus.INACTIVE.equals(location.getStatus())) {
            throw new BusinessException("Cannot export/import product at inactive location");
        }

        if (!inventoryItem.isTracked()) {
            throw new BusinessException("Cannot export/import untracked product");
        }

        InventoryLevel inventoryLevel = inventoryLevelRepository
                .findByInventoryItemAndLocation(inventoryItem, location)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory Level not found"));

        inventoryLevel.adjust(req.delta());
        Long onHandAfter = inventoryLevel.getOnHand();
        InventoryAdjustment inventoryAdjustment = new InventoryAdjustment(
                inventoryItem,
                location,
                req.requestId(),
                req.delta(),
                onHandAfter,
                req.reason(),
                req.note()
        );
        return inventoryAdjustmentMapper.toResponse(
                inventoryAdjustmentRepository.save(inventoryAdjustment)
        );
    }


    @Transactional(readOnly = true)
    public Page<InventoryAdjustmentResponse> findAll(
            Long inventoryItemId,
            Long locationId,
            Pageable pageable
    ) {
        return inventoryAdjustmentRepository
                .findByInventoryItemIdAndLocationId(inventoryItemId, locationId, pageable)
                .map(inventoryAdjustmentMapper::toResponse);
    }
}
