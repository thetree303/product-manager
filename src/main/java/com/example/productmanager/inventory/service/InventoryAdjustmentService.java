package com.example.productmanager.inventory.service;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.common.exception.DuplicateResourceException;
import com.example.productmanager.common.exception.ResourceNotFoundException;
import com.example.productmanager.common.utils.PageableValidator;
import com.example.productmanager.inventory.dto.InventoryAdjustmentRequest;
import com.example.productmanager.inventory.dto.InventoryAdjustmentResponse;
import com.example.productmanager.inventory.entity.InventoryAdjustment;
import com.example.productmanager.inventory.entity.InventoryItem;
import com.example.productmanager.inventory.entity.InventoryLevel;
import com.example.productmanager.inventory.mapper.InventoryAdjustmentMapper;
import com.example.productmanager.inventory.repository.InventoryAdjustmentRepository;
import com.example.productmanager.inventory.repository.InventoryLevelRepository;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.location.enums.LocationStatus;
import com.example.productmanager.product.enums.ProductStatus;
import com.example.productmanager.user.entity.User;
import com.example.productmanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class InventoryAdjustmentService {
    private final InventoryLevelRepository inventoryLevelRepository;
    private final InventoryAdjustmentRepository inventoryAdjustmentRepository;
    private final UserRepository userRepository;

    private final InventoryAdjustmentMapper inventoryAdjustmentMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "actor.id", "requestId", "delta", "onHandAfter", "reason", "createdAt"
    );

    @Transactional
    public InventoryAdjustmentResponse create(InventoryAdjustmentRequest req, Long actorId) {
        if (inventoryAdjustmentRepository.existsByRequestId(req.requestId())) {
            throw new DuplicateResourceException("Request ID already exists");
        }

        InventoryLevel inventoryLevel = inventoryLevelRepository
                .findByInventoryItemIdAndLocationId(req.inventoryItemId(), req.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory level for adjustment not found"));

        User actor = userRepository.getReferenceById(actorId);

        InventoryItem inventoryItem = inventoryLevel.getInventoryItem();
        Location location = inventoryLevel.getLocation();

        if (ProductStatus.ARCHIVED.equals(inventoryItem.getVariant().getProduct().getStatus())) {
            throw new BusinessException("Cannot export/import archived product");
        }

        if (LocationStatus.INACTIVE.equals(location.getStatus())) {
            throw new BusinessException("Cannot export/import product at inactive location");
        }

        if (!inventoryItem.isTracked()) {
            throw new BusinessException("Cannot export/import untracked product");
        }

        inventoryLevel.adjust(req.delta());
        Long onHandAfter = inventoryLevel.getOnHand();
        InventoryAdjustment inventoryAdjustment = new InventoryAdjustment(
                inventoryItem,
                location,
                actor,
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
                .findByInventoryItemIdAndLocationId(
                        inventoryItemId,
                        locationId,
                        PageableValidator.validate(pageable, ALLOWED_SORT_FIELDS, 30)
                )
                .map(inventoryAdjustmentMapper::toResponse);
    }
}
