package com.example.productmanager.inventory.repository;

import com.example.productmanager.inventory.entity.InventoryLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryLevelRepository extends JpaRepository<InventoryLevel, Long> {
    Boolean existsByInventoryItemIdAndLocationId(Long inventoryItemId, Long locationId);

    @EntityGraph(attributePaths = {"location", "inventoryItem", "inventoryItem.variant"})
    Page<InventoryLevel> findByInventoryItemIdAndLocationId(
            Long inventoryItemId,
            Long locationId,
            Pageable pageable
    );

    @EntityGraph(attributePaths =
            {"location", "inventoryItem", "inventoryItem.variant", "inventoryItem.variant.product"})
    Optional<InventoryLevel> findByInventoryItemIdAndLocationId(
            Long inventoryItemId,
            Long locationId
    );

    @EntityGraph(attributePaths = {"location", "inventoryItem", "inventoryItem.variant"})
    Page<InventoryLevel> findByInventoryItemId(
            Long inventoryItemId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"location", "inventoryItem", "inventoryItem.variant"})
    Page<InventoryLevel> findByLocationId(
            Long locationId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"location", "inventoryItem", "inventoryItem.variant"})
    Page<InventoryLevel> findAll(
            Pageable pageable
    );
}
