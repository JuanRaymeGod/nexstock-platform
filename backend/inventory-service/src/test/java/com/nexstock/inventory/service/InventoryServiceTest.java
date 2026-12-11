package com.nexstock.inventory.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private StockRepository stocks;

    @Mock
    private MovementRepository movements;

    @Mock
    private WarehouseService warehouseService;

    @Mock
    private ProductCatalogValidator productValidator;

    @InjectMocks
    private InventoryService inventoryService;

    private Warehouse mainWarehouse;
    private Warehouse secondaryWarehouse;
    private UUID productId;

    @BeforeEach
    void setUp() {
        mainWarehouse = new Warehouse("Almacén Principal", "Ica Centro");
        secondaryWarehouse = new Warehouse("Almacén Secundario", "Ica Sur");
        productId = UUID.randomUUID();
    }

    @Test
    void registerEntry_initializesStockAndSavesEntryMovement() {
        Stock initialStock = new Stock(mainWarehouse, productId);
        when(warehouseService.getActiveWarehouse(mainWarehouse.getId())).thenReturn(mainWarehouse);
        when(stocks.findForUpdate(mainWarehouse.getId(), productId)).thenReturn(Optional.of(initialStock));
        when(stocks.save(any(Stock.class))).thenAnswer(inv -> inv.getArgument(0));

        StockResponse response = inventoryService.registerEntry(
            new MovementRequest(mainWarehouse.getId(), productId, 20, "Compra inicial")
        );

        assertThat(response.quantity()).isEqualTo(20);
        assertThat(response.warehouseId()).isEqualTo(mainWarehouse.getId());
        assertThat(response.productId()).isEqualTo(productId);

        verify(stocks).initIfAbsent(any(UUID.class), eq(mainWarehouse.getId()), eq(productId));
        ArgumentCaptor<InventoryMovement> movementCaptor = ArgumentCaptor.forClass(InventoryMovement.class);
        verify(movements).save(movementCaptor.capture());
        assertThat(movementCaptor.getValue().getMovementType()).isEqualTo(MovementType.ENTRY);
        assertThat(movementCaptor.getValue().getQuantity()).isEqualTo(20);
        assertThat(movementCaptor.getValue().getTransferReference()).isNull();
    }

    @Test
    void registerExit_subtractsStockAndSavesExitMovement() {
        Stock existingStock = new Stock(mainWarehouse, productId);
        existingStock.add(20);
        when(warehouseService.getActiveWarehouse(mainWarehouse.getId())).thenReturn(mainWarehouse);
        when(stocks.findForUpdate(mainWarehouse.getId(), productId)).thenReturn(Optional.of(existingStock));
        when(stocks.save(any(Stock.class))).thenAnswer(inv -> inv.getArgument(0));

        StockResponse response = inventoryService.registerExit(
            new MovementRequest(mainWarehouse.getId(), productId, 5, "Venta")
        );

        assertThat(response.quantity()).isEqualTo(15);
        ArgumentCaptor<InventoryMovement> movementCaptor = ArgumentCaptor.forClass(InventoryMovement.class);
        verify(movements).save(movementCaptor.capture());
        assertThat(movementCaptor.getValue().getMovementType()).isEqualTo(MovementType.EXIT);
        assertThat(movementCaptor.getValue().getQuantity()).isEqualTo(5);
    }

    @Test
    void registerExit_throwsBusinessRuleExceptionWhenInsufficientStock() {
        Stock existingStock = new Stock(mainWarehouse, productId);
        existingStock.add(15);
        when(warehouseService.getActiveWarehouse(mainWarehouse.getId())).thenReturn(mainWarehouse);
        when(stocks.findForUpdate(mainWarehouse.getId(), productId)).thenReturn(Optional.of(existingStock));

        MovementRequest request = new MovementRequest(mainWarehouse.getId(), productId, 20, "Salida excesiva");

        assertThatThrownBy(() -> inventoryService.registerExit(request))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Insufficient stock in the selected warehouse.");

        assertThat(existingStock.getQuantity()).isEqualTo(15);
        verify(stocks, never()).save(any());
        verify(movements, never()).save(any());
    }

    @Test
    void transfer_movesStockAtomicallyAndSharesTransferReference() {
        Stock sourceStock = new Stock(mainWarehouse, productId);
        sourceStock.add(15);
        Stock destinationStock = new Stock(secondaryWarehouse, productId);

        when(warehouseService.getActiveWarehouse(mainWarehouse.getId())).thenReturn(mainWarehouse);
        when(warehouseService.getActiveWarehouse(secondaryWarehouse.getId())).thenReturn(secondaryWarehouse);
        when(stocks.findForUpdate(mainWarehouse.getId(), productId)).thenReturn(Optional.of(sourceStock));
        when(stocks.findForUpdate(secondaryWarehouse.getId(), productId)).thenReturn(Optional.of(destinationStock));

        inventoryService.transfer(
            new TransferRequest(mainWarehouse.getId(), secondaryWarehouse.getId(), productId, 7, "Reposición sucursal")
        );

        assertThat(sourceStock.getQuantity()).isEqualTo(8);
        assertThat(destinationStock.getQuantity()).isEqualTo(7);

        ArgumentCaptor<InventoryMovement> movementCaptor = ArgumentCaptor.forClass(InventoryMovement.class);
        verify(movements, times(2)).save(movementCaptor.capture());

        List<InventoryMovement> savedMovements = movementCaptor.getAllValues();
        assertThat(savedMovements.get(0).getMovementType()).isEqualTo(MovementType.TRANSFER_OUT);
        assertThat(savedMovements.get(1).getMovementType()).isEqualTo(MovementType.TRANSFER_IN);
        assertThat(savedMovements.get(0).getTransferReference()).isNotNull();
        assertThat(savedMovements.get(0).getTransferReference())
            .isEqualTo(savedMovements.get(1).getTransferReference());
    }

    @Test
    void transfer_throwsWhenSourceAndDestinationAreEqual() {
        UUID sameId = mainWarehouse.getId();
        TransferRequest request = new TransferRequest(sameId, sameId, productId, 5, "Inválido");

        assertThatThrownBy(() -> inventoryService.transfer(request))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Source and destination warehouses must be different.");

        verifyNoInteractions(stocks, movements);
    }

    @Test
    void getMovements_filtersByWarehouseAndProductWhenBothProvided() {
        InventoryMovement movement = new InventoryMovement(
            mainWarehouse, productId, MovementType.ENTRY, 10, "Ingreso", null
        );
        when(movements.findTop100ByWarehouseIdAndProductIdOrderByCreatedAtDesc(mainWarehouse.getId(), productId))
            .thenReturn(List.of(movement));

        List<MovementResponse> result = inventoryService.getMovements(mainWarehouse.getId(), productId);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().warehouseId()).isEqualTo(mainWarehouse.getId());
        assertThat(result.getFirst().productId()).isEqualTo(productId);
        verify(movements).findTop100ByWarehouseIdAndProductIdOrderByCreatedAtDesc(mainWarehouse.getId(), productId);
        verify(movements, never()).findTop100ByWarehouseIdOrderByCreatedAtDesc(any());
    }

    @Test
    void getStock_throwsResourceNotFoundWhenRecordDoesNotExist() {
        when(warehouseService.getWarehouse(mainWarehouse.getId())).thenReturn(mainWarehouse);
        when(stocks.findByWarehouseIdAndProductId(mainWarehouse.getId(), productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.getStock(mainWarehouse.getId(), productId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Stock record not found.");
    }
}