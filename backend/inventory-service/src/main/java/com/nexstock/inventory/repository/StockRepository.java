package com.nexstock.inventory.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nexstock.inventory.entity.Stock;

import jakarta.persistence.LockModeType;

public interface StockRepository extends JpaRepository<Stock, UUID> {
    Optional<Stock> findByWarehouseIdAndProductId(UUID warehouseId, UUID productId);
    List<Stock> findByWarehouseId(UUID warehouseId);
    List<Stock> findByProductId(UUID productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Stock s where s.warehouse.id = :warehouseId and s.productId = :productId")
    Optional<Stock> findForUpdate(@Param("warehouseId") UUID warehouseId,
                                  @Param("productId") UUID productId);

    @Modifying
    @Query(value = """
        INSERT INTO stocks (id, warehouse_id, product_id, quantity, version, updated_at)
        VALUES (:id, :warehouseId, :productId, 0, 0, CURRENT_TIMESTAMP)
        ON CONFLICT (warehouse_id, product_id) DO NOTHING
        """, nativeQuery = true)
    void initIfAbsent(@Param("id") UUID id,
                      @Param("warehouseId") UUID warehouseId,
                      @Param("productId") UUID productId);
}