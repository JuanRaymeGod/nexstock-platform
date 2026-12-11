package com.nexstock.inventory.dto;

import com.nexstock.inventory.entity.Stock;
import java.time.LocalDateTime;
import java.util.UUID;

public record StockResponse(UUID id, UUID warehouseId, String warehouseName,
                            UUID productId, int quantity, LocalDateTime updatedAt) {
    public static StockResponse from(Stock s) {
        return new StockResponse(s.getId(), s.getWarehouse().getId(), s.getWarehouse().getName(),
                                 s.getProductId(), s.getQuantity(), s.getUpdatedAt());
    }
}
