package com.example.productmanager.inventory.repository;

import com.example.productmanager.inventory.entity.InventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    @EntityGraph(attributePaths = {"variant", "variant.product"})
    Optional<InventoryItem> findById(Long id);

    @EntityGraph(attributePaths = "variant")
    Page<InventoryItem> findAll(Pageable pageable);
}
