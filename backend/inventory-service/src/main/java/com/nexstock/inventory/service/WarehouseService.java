package com.nexstock.inventory.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexstock.inventory.dto.WarehouseRequest;
import com.nexstock.inventory.dto.WarehouseResponse;
import com.nexstock.inventory.entity.Warehouse;
import com.nexstock.inventory.exception.BusinessRuleException;
import com.nexstock.inventory.exception.ResourceNotFoundException;
import com.nexstock.inventory.repository.StockRepository;
import com.nexstock.inventory.repository.WarehouseRepository;

@Service
@Transactional
public class WarehouseService {

    private final WarehouseRepository warehouses;
    private final StockRepository stocks;

    public WarehouseService(WarehouseRepository warehouses, StockRepository stocks) {
        this.warehouses = warehouses;
        this.stocks = stocks;
    }

    public WarehouseResponse create(WarehouseRequest request) {
        String normalizedName = request.name().trim();
        if (warehouses.existsByNameIgnoreCase(normalizedName)) {
            throw new BusinessRuleException("A warehouse with that name already exists.");
        }
        return WarehouseResponse.from(warehouses.save(new Warehouse(normalizedName, request.address())));
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> findAll() {
        return warehouses.findAll().stream().map(WarehouseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public WarehouseResponse findById(UUID id) {
        return WarehouseResponse.from(getWarehouse(id));
    }

    public WarehouseResponse update(UUID id, WarehouseRequest request) {
        Warehouse warehouse = getActiveWarehouse(id);
        String normalizedName = request.name().trim();
        if (!warehouse.getName().equalsIgnoreCase(normalizedName)
            && warehouses.existsByNameIgnoreCase(normalizedName)) {
            throw new BusinessRuleException("A warehouse with that name already exists.");
        }
        warehouse.update(normalizedName, request.address());
        return WarehouseResponse.from(warehouses.save(warehouse));
    }

    public void deactivate(UUID id) {
        Warehouse warehouse = getActiveWarehouse(id);
        boolean hasStock = stocks.findByWarehouseId(id).stream().anyMatch(s -> s.getQuantity() > 0);
        if (hasStock) {
            throw new BusinessRuleException("Move or remove all stock before deactivating this warehouse.");
        }
        warehouse.deactivate();
        warehouses.save(warehouse);
    }

    @Transactional(readOnly = true)
    public Warehouse getWarehouse(UUID id) {
        return warehouses.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + id));
    }

    @Transactional(readOnly = true)
    public Warehouse getActiveWarehouse(UUID id) {
        Warehouse warehouse = getWarehouse(id);
        if (!warehouse.isActive()) {
            throw new BusinessRuleException("The warehouse is inactive.");
        }
        return warehouse;
    }
}