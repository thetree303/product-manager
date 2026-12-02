package com.example.productmanager.product.entity;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.inventory.entity.InventoryItem;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "variants")
public class Variant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "product_id",
            nullable = false
    )
    private Product product;

    @Setter
    @OneToOne(mappedBy = "variant")
    private InventoryItem inventoryItem;

    @Column(name = "sku", nullable = false, unique = true, length = 50)
    private String sku;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    @PositiveOrZero(message = "Price must not be negative")
    private BigDecimal price;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "version", nullable = false)
    @Version
    private Long version;

    public Variant(
            String sku,
            String name,
            String description,
            BigDecimal price,
            Product product
    ) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
        this.product = product;
    }

    public void update(
            String sku,
            String name,
            String description,
            BigDecimal price
    ) {
        boolean modified = false;

        if (sku != null && !sku.isBlank()) {
            this.sku = sku;
            modified = true;
        }

        if (name != null && !name.isBlank()) {
            this.name = name;
            modified = true;
        }

        if (description != null) {
            this.description = description;
            modified = true;
        }

        if (price != null) {
            if (price.compareTo(BigDecimal.ZERO) < 0)
                throw new BusinessException("Price cannot be negative");

            this.price = price;
            modified = true;
        }

        if (modified) {
            this.updatedAt = Instant.now();
        }
    }
}
