package com.example.productmanager.inventory.entity;

import com.example.productmanager.product.entity.Variant;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false, unique = true)
    private Variant variant;

    @Column(name = "tracked", nullable = false)
    private boolean tracked = true;

    @Column(name = "cost_price", nullable = false, precision = 19, scale = 2)
    @PositiveOrZero(message = "Cost Price must not be negative")
    private BigDecimal costPrice;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "version", nullable = false)
    @Version
    private Long version;

    public InventoryItem(
            Variant variant,
            boolean tracked,
            BigDecimal costPrice
    ) {
        this.variant = variant;
        this.tracked = tracked;
        this.costPrice = costPrice;
    }

    public void update(
            Boolean tracked,
            BigDecimal costPrice
    ) {
        boolean modified = false;

        if (tracked != null && !tracked.equals(this.tracked)) {
            this.tracked = tracked;
            modified = true;
        }

        if (costPrice != null && costPrice.compareTo(this.costPrice) != 0) {
            this.costPrice = costPrice;
            modified = true;
        }

        if (modified) {
            updatedAt = Instant.now();
        }
    }
}
