package com.example.productmanager.inventory.entity;

import com.example.productmanager.inventory.enums.InventoryAdjustmentReason;
import com.example.productmanager.location.entity.Location;
import com.example.productmanager.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Getter
@Immutable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "inventory_adjustments",
        indexes = {
                @Index(
                        name = "idx_adjustment_inventory_item_location_created_at",
                        columnList = "inventory_item_id, location_id, created_at"
                ),
        }
)
@Check(constraints = "delta <> 0")
public class InventoryAdjustment {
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

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "actor_id",
            nullable = false
    )
    private User actor;

    @Column(name = "request_id", nullable = false, unique = true, length = 50)
    private String requestId;

    @Column(name = "delta", nullable = false)
    private Long delta;

    @Column(name = "on_hand_after", nullable = false)
    private Long onHandAfter;

    @Column(name = "reason", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryAdjustmentReason reason;

    @Column(name = "note", length = 2000)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    public InventoryAdjustment(
            InventoryItem inventoryItem,
            Location location,
            User actor,
            String requestId,
            Long delta,
            Long onHandAfter,
            InventoryAdjustmentReason reason,
            String note
    ) {
        this.inventoryItem = inventoryItem;
        this.location = location;
        this.actor = actor;
        this.requestId = requestId;
        this.delta = delta;
        this.onHandAfter = onHandAfter;
        this.reason = reason;
        this.note = note;
    }
}
