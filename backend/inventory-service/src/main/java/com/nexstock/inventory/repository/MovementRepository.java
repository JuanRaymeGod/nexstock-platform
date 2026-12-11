package com.nexstock.inventory.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nexstock.inventory.entity.InventoryMovement;

public interface MovementRepository extends JpaRepository<InventoryMovement, UUID> {
    List<InventoryMovement> findTop100ByWarehouseIdAndProductIdOrderByCreatedAtDesc(UUID warehouseId, UUID productId);
    List<InventoryMovement> findTop100ByWarehouseIdOrderByCreatedAtDesc(UUID warehouseId);
    List<InventoryMovement> findTop100ByProductIdOrderByCreatedAtDesc(UUID productId);
    List<InventoryMovement> findTop100ByOrderByCreatedAtDesc();
}