package com.nexstock.inventory.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexstock.inventory.dto.MovementRequest;
import com.nexstock.inventory.dto.MovementResponse;
import com.nexstock.inventory.dto.StockResponse;
import com.nexstock.inventory.dto.TransferRequest;
import com.nexstock.inventory.entity.InventoryMovement;
import com.nexstock.inventory.entity.MovementType;
import com.nexstock.inventory.entity.Stock;
import com.nexstock.inventory.entity.Warehouse;
import com.nexstock.inventory.exception.BusinessRuleException;
import com.nexstock.inventory.exception.ResourceNotFoundException;
import com.nexstock.inventory.repository.MovementRepository;
import com.nexstock.inventory.repository.StockRepository;

@Service
@Transactional
public class InventoryService {

    private final StockRepository stocks;
    private final MovementRepository movements;
    private final WarehouseService warehouseService;
    private final ProductCatalogValidator productValidator;

    public InventoryService(StockRepository stocks,
                            MovementRepository movements,
                            WarehouseService warehouseService,
                            ProductCatalogValidator productValidator) {
        this.stocks = stocks;
        this.movements = movements;
        this.warehouseService = warehouseService;
        this.productValidator = productValidator;
    }

    public StockResponse registerEntry(MovementRequest request) {
        int quantity = validateQuantity(request.quantity());
        Warehouse warehouse = warehouseService.getActiveWarehouse(request.warehouseId());
        productValidator.validateProductExists(request.productId());

        Stock stock = getOrCreateStock(warehouse, request.productId());
        stock.add(quantity);
        stocks.save(stock);

        movements.save(new InventoryMovement(
            warehouse,
            request.productId(),
            MovementType.ENTRY,
            quantity,
            request.description(),
            null
        ));
        return StockResponse.from(stock);
    }

    public StockResponse registerExit(MovementRequest request) {
        int quantity = validateQuantity(request.quantity());
        Warehouse warehouse = warehouseService.getActiveWarehouse(request.warehouseId());
        productValidator.validateProductExists(request.productId());

        Stock stock = stocks.findForUpdate(warehouse.getId(), request.productId())
            .orElseThrow(() -> new BusinessRuleException("There is no stock record for this product in the warehouse."));
        try {
            stock.subtract(quantity);
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleException(ex.getMessage());
        }
        stocks.save(stock);

        movements.save(new InventoryMovement(
            warehouse,
            request.productId(),
            MovementType.EXIT,
            quantity,
            request.description(),
            null
        ));
        return StockResponse.from(stock);
    }

    public void transfer(TransferRequest request) {
        int quantity = validateQuantity(request.quantity());
        if (request.sourceWarehouseId().equals(request.destinationWarehouseId())) {
            throw new BusinessRuleException("Source and destination warehouses must be different.");
        }
        Warehouse source = warehouseService.getActiveWarehouse(request.sourceWarehouseId());
        Warehouse destination = warehouseService.getActiveWarehouse(request.destinationWarehouseId());
        productValidator.validateProductExists(request.productId());

        // Lock in deterministic UUID order to prevent cross-warehouse deadlocks.
        UUID firstId = source.getId().compareTo(destination.getId()) < 0 ? source.getId() : destination.getId();
        UUID secondId = firstId.equals(source.getId()) ? destination.getId() : source.getId();
        Stock first = lockOrCreate(firstId, request.productId());
        Stock second = lockOrCreate(secondId, request.productId());
        Stock sourceStock = source.getId().equals(first.getWarehouse().getId()) ? first : second;
        Stock destinationStock = destination.getId().equals(first.getWarehouse().getId()) ? first : second;

        try {
            sourceStock.subtract(quantity);
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleException(ex.getMessage());
        }
        destinationStock.add(quantity);
        stocks.saveAll(List.of(sourceStock, destinationStock));

        UUID transferId = UUID.randomUUID();
        movements.save(new InventoryMovement(
            source,
            request.productId(),
            MovementType.TRANSFER_OUT,
            quantity,
            request.description(),
            transferId
        ));
        movements.save(new InventoryMovement(
            destination,
            request.productId(),
            MovementType.TRANSFER_IN,
            quantity,
            request.description(),
            transferId
        ));
    }

    @Transactional(readOnly = true)
    public StockResponse getStock(UUID warehouseId, UUID productId) {
        warehouseService.getWarehouse(warehouseId);
        Stock stock = stocks.findByWarehouseIdAndProductId(warehouseId, productId)
            .orElseThrow(() -> new ResourceNotFoundException("Stock record not found."));
        return StockResponse.from(stock);
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getByWarehouse(UUID warehouseId) {
        warehouseService.getWarehouse(warehouseId);
        return stocks.findByWarehouseId(warehouseId).stream().map(StockResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getByProduct(UUID productId) {
        return stocks.findByProductId(productId).stream().map(StockResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MovementResponse> getMovements(UUID warehouseId, UUID productId) {
        if (warehouseId != null && productId != null) {
            return movements.findTop100ByWarehouseIdAndProductIdOrderByCreatedAtDesc(warehouseId, productId)
                .stream().map(MovementResponse::from).toList();
        }
        if (warehouseId != null) {
            return movements.findTop100ByWarehouseIdOrderByCreatedAtDesc(warehouseId)
                .stream().map(MovementResponse::from).toList();
        }
        if (productId != null) {
            return movements.findTop100ByProductIdOrderByCreatedAtDesc(productId)
                .stream().map(MovementResponse::from).toList();
        }
        return movements.findTop100ByOrderByCreatedAtDesc()
            .stream().map(MovementResponse::from).toList();
    }

    private Stock getOrCreateStock(Warehouse warehouse, UUID productId) {
        stocks.initIfAbsent(UUID.randomUUID(), warehouse.getId(), productId);
        return stocks.findForUpdate(warehouse.getId(), productId)
            .orElseThrow(() -> new IllegalStateException("Unable to lock stock record after initialization."));
    }

    private Stock lockOrCreate(UUID warehouseId, UUID productId) {
        warehouseService.getActiveWarehouse(warehouseId);
        stocks.initIfAbsent(UUID.randomUUID(), warehouseId, productId);
        return stocks.findForUpdate(warehouseId, productId)
            .orElseThrow(() -> new IllegalStateException("Unable to lock stock record after initialization."));
    }

    private int validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessRuleException("Quantity must be greater than zero.");
        }
        return quantity;
    }
}