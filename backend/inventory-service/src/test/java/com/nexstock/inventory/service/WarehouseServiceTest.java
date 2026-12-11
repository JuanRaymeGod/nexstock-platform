package com.nexstock.inventory.service;

import com.nexstock.inventory.dto.WarehouseRequest;
import com.nexstock.inventory.dto.WarehouseResponse;
import com.nexstock.inventory.entity.Stock;
import com.nexstock.inventory.entity.Warehouse;
import com.nexstock.inventory.exception.BusinessRuleException;
import com.nexstock.inventory.repository.StockRepository;
import com.nexstock.inventory.repository.WarehouseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

    @Mock
    private WarehouseRepository warehouses;

    @Mock
    private StockRepository stocks;

    @InjectMocks
    private WarehouseService warehouseService;

    @Test
    void create_savesNormalizedWarehouse() {
        when(warehouses.existsByNameIgnoreCase("Almacén Central")).thenReturn(false);
        when(warehouses.save(any(Warehouse.class))).thenAnswer(inv -> inv.getArgument(0));

        WarehouseResponse response = warehouseService.create(new WarehouseRequest("  Almacén Central  ", "Av. Principal 100"));

        assertThat(response.name()).isEqualTo("Almacén Central");
        assertThat(response.active()).isTrue();
    }

    @Test
    void create_throwsWhenWarehouseNameAlreadyExists() {
        when(warehouses.existsByNameIgnoreCase("Almacén Central")).thenReturn(true);

        assertThatThrownBy(() -> warehouseService.create(new WarehouseRequest("Almacén Central", "Dir")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("A warehouse with that name already exists.");

        verify(warehouses, never()).save(any());
    }

    @Test
    void findById_allowsReadingInactiveWarehouse() {
        Warehouse warehouse = new Warehouse("Almacén Antiguo", "Zona Industrial");
        warehouse.deactivate();
        when(warehouses.findById(warehouse.getId())).thenReturn(Optional.of(warehouse));

        WarehouseResponse response = warehouseService.findById(warehouse.getId());

        assertThat(response.id()).isEqualTo(warehouse.getId());
        assertThat(response.active()).isFalse();
    }

    @Test
    void deactivate_throwsWhenWarehouseStillHasStock() {
        Warehouse warehouse = new Warehouse("Almacén Principal", "Ica");
        Stock stock = new Stock(warehouse, UUID.randomUUID());
        stock.add(3);

        when(warehouses.findById(warehouse.getId())).thenReturn(Optional.of(warehouse));
        when(stocks.findByWarehouseId(warehouse.getId())).thenReturn(List.of(stock));

        assertThatThrownBy(() -> warehouseService.deactivate(warehouse.getId()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Move or remove all stock before deactivating this warehouse.");

        assertThat(warehouse.isActive()).isTrue();
        verify(warehouses, never()).save(any());
    }
}