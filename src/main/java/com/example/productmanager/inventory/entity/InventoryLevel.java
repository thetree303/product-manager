package com.example.productmanager.inventory.entity;

import com.example.productmanager.common.exception.BusinessException;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.location.enums.LocationStatus;
import com.example.productmanager.product.enums.ProductStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Getter
@NoArgsConstructor
@Entity
@Table(
        name = "inventory_levels",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventory_item_location",
                        columnNames = {"inventory_item_id", "location_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_location_id",
                        columnList = "location_id"
                )
        }
)
// available (kha dung) khong duoc vuot qua onHand (co san)
@Check(
        constraints = "available >= 0 AND available <= on_hand AND on_hand >= 0"
)
public class InventoryLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "inventory_item_id",
            nullable = false
    )
    private InventoryItem inventoryItem;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "location_id",
            nullable = false
    )
    private Location location;

    @Column(name = "on_hand", nullable = false)
    @Min(value = 0)
    private Long onHand = 0L;

    @Column(name = "available", nullable = false)
    @Min(value = 0)
    private Long available = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "version", nullable = false)
    @Version
    private Long version;


    public InventoryLevel(
            InventoryItem inventoryItem,
            Location location
    ) {
        if (ProductStatus.ARCHIVED.equals(inventoryItem.getVariant().getProduct().getStatus())) {
            throw new BusinessException("Cannot connect archived product");
        }

        if (LocationStatus.INACTIVE.equals(location.getStatus())) {
            throw new BusinessException("Cannot connect product to inactive location");
        }

        if (!inventoryItem.isTracked()) {
            throw new BusinessException("Cannot connect untracked product");
        }

        this.location = location;
        this.inventoryItem = inventoryItem;
    }

    public void adjust(Long delta) {
        try {
            if (delta == null || delta.equals(0L)) {
                throw new BusinessException("Delta cannot be null or zero");
            }

            long newOnHand = Math.addExact(this.onHand, delta);
            long newAvailable = Math.addExact(this.available, delta);

            // Khong duoc xuat qua so hang trong kho
            if (newAvailable < 0 || newOnHand < 0) {
                throw new BusinessException("Insufficient items. Cannot adjust");
            }

            this.onHand = newOnHand;
            this.available = newAvailable;
            this.updatedAt = Instant.now();
        } catch (ArithmeticException e) {
            throw new BusinessException("Inventory level overflow. Cannot adjust");
        }
    }
}
