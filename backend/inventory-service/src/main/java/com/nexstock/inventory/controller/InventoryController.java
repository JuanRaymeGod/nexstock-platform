package com.nexstock.inventory.controller;

import com.nexstock.inventory.dto.*;
import com.nexstock.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    private final InventoryService service;
    public InventoryController(InventoryService service) { this.service = service; }

    @PostMapping("/entries")
    public ResponseEntity<StockResponse> entry(@Valid @RequestBody MovementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registerEntry(request));
    }

    @PostMapping("/exits")
    public StockResponse exit(@Valid @RequestBody MovementRequest request) {
        return service.registerExit(request);
    }

    @PostMapping("/transfers")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferRequest request) {
        service.transfer(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stock")
    public StockResponse getStock(@RequestParam UUID warehouseId, @RequestParam UUID productId) {
        return service.getStock(warehouseId, productId);
    }

    @GetMapping("/warehouses/{warehouseId}/stock")
    public List<StockResponse> getByWarehouse(@PathVariable UUID warehouseId) {
        return service.getByWarehouse(warehouseId);
    }

    @GetMapping("/products/{productId}/stock")
    public List<StockResponse> getByProduct(@PathVariable UUID productId) {
        return service.getByProduct(productId);
    }

    @GetMapping("/movements")
    public List<MovementResponse> movements(@RequestParam(required = false) UUID warehouseId,
                                            @RequestParam(required = false) UUID productId) {
        return service.getMovements(warehouseId, productId);
    }
}
