package com.example.productmanager.product.repository;

import com.example.productmanager.product.entity.Variant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface VariantRepository extends JpaRepository<Variant, Long> {

    Boolean existsBySku(String sku);

    @EntityGraph(attributePaths = "inventoryItem")
    Page<Variant> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "inventoryItem")
    Optional<Variant> findById(Long id);

    @EntityGraph(attributePaths = "inventoryItem")
    Optional<Variant> findBySku(String sku);

    @Query("SELECT v.sku FROM Variant v WHERE v.sku IN :skus")
    List<String> findExistingSkus(List<String> skus);

    @EntityGraph(attributePaths = "inventoryItem")
    List<Variant> findByProductIdIn(Collection<Long> productIds);

    @EntityGraph(attributePaths = "inventoryItem")
    List<Variant> findByProductId(Long productId);
}
