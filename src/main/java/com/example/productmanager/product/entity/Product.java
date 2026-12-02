package com.example.productmanager.product.entity;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.product.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", nullable = true, length = 2000)
    private String description;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.DRAFT;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "version", nullable = false)
    @Version
    private Long version;

    @OneToMany(
            mappedBy = "product",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            orphanRemoval = false
    )
    private List<Variant> variants = new ArrayList<>();


    public Product(
            String name,
            String description,
            ProductStatus status
    ) {
        this.name = name;
        this.description = description;
        if (status != null) this.status = status;
    }

    public List<Variant> getVariants() {
        return Collections.unmodifiableList(variants);
    }

    public void addVariants(Variant variant) {
        if (variant == null) throw new BusinessException("Variant cannot be null");

        if (!variants.contains(variant)) {
            variants.add(variant);
            variant.setProduct(this);
        }
    }

    public void update(
            String name,
            String description,
            ProductStatus status
    ) {
        boolean modified = false;

        if (name != null && !name.isBlank()) {
            this.name = name;
            modified = true;
        }

        if (description != null) {
            this.description = description;
            modified = true;
        }

        if (status != null) {
            this.status = status;
            modified = true;
        }

        if (modified) {
            updatedAt = Instant.now();
        }
    }
}
