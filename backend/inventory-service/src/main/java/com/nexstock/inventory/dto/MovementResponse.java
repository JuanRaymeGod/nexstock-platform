package com.nexstock.inventory.dto;

import com.nexstock.inventory.entity.InventoryMovement;
import com.nexstock.inventory.entity.MovementType;
import java.time.LocalDateTime;
import java.util.UUID;

public record MovementResponse(UUID id, UUID warehouseId, String warehouseName,
                               UUID productId, MovementType movementType, int quantity,
                               String description, UUID transferReference, LocalDateTime createdAt) {
    public static MovementResponse from(InventoryMovement m) {
        return new MovementResponse(m.getId(), m.getWarehouse().getId(), m.getWarehouse().getName(),
            m.getProductId(), m.getMovementType(), m.getQuantity(), m.getDescription(),
            m.getTransferReference(), m.getCreatedAt());
    }
}
