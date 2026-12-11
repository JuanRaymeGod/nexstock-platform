package com.nexstock.inventory.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "stocks",
       uniqueConstraints = @UniqueConstraint(name = "uk_stock_warehouse_product",
                                             columnNames = {"warehouse_id", "product_id"}))
public class Stock {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private int quantity;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Stock() {}

    public Stock(Warehouse warehouse, UUID productId) {
        this.id = UUID.randomUUID();
        this.warehouse = warehouse;
        this.productId = productId;
        this.quantity = 0;
        this.updatedAt = LocalDateTime.now();
    }

    public void add(int amount) {
        this.quantity = Math.addExact(this.quantity, amount);
        this.updatedAt = LocalDateTime.now();
    }

    public void subtract(int amount) {
        if (amount > quantity) {
            throw new IllegalArgumentException("Insufficient stock in the selected warehouse.");
        }
        this.quantity -= amount;
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public Warehouse getWarehouse() { return warehouse; }
    public UUID getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public long getVersion() { return version; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
