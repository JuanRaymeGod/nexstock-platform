package com.nexstock.inventory.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "inventory_movements", indexes = {
    @Index(name = "idx_movement_warehouse_created", columnList = "warehouse_id, created_at"),
    @Index(name = "idx_movement_product_created", columnList = "product_id, created_at")
})
public class InventoryMovement {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, length = 20)
    private MovementType movementType;

    @Column(nullable = false)
    private int quantity;

    @Column(length = 500)
    private String description;

    @Column(name = "transfer_reference")
    private UUID transferReference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected InventoryMovement() {}

    public InventoryMovement(Warehouse warehouse, UUID productId, MovementType movementType,
                             int quantity, String description, UUID transferReference) {
        this.id = UUID.randomUUID();
        this.warehouse = warehouse;
        this.productId = productId;
        this.movementType = movementType;
        this.quantity = quantity;
        this.description = description;
        this.transferReference = transferReference;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public Warehouse getWarehouse() { return warehouse; }
    public UUID getProductId() { return productId; }
    public MovementType getMovementType() { return movementType; }
    public int getQuantity() { return quantity; }
    public String getDescription() { return description; }
    public UUID getTransferReference() { return transferReference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
