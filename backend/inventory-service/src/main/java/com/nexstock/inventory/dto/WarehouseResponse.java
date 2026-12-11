package com.nexstock.inventory.dto;

import com.nexstock.inventory.entity.Warehouse;
import java.time.LocalDateTime;
import java.util.UUID;

public record WarehouseResponse(UUID id, String name, String address, boolean active,
                                LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static WarehouseResponse from(Warehouse w) {
        return new WarehouseResponse(w.getId(), w.getName(), w.getAddress(), w.isActive(),
                                     w.getCreatedAt(), w.getUpdatedAt());
    }
}
