package com.nexstock.inventory.repository;

import com.nexstock.inventory.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
    boolean existsByNameIgnoreCase(String name);
}
