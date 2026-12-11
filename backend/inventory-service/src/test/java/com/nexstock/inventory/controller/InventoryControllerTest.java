package com.nexstock.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexstock.inventory.dto.MovementRequest;
import com.nexstock.inventory.dto.StockResponse;
import com.nexstock.inventory.dto.TransferRequest;
import com.nexstock.inventory.exception.ApiExceptionHandler;
import com.nexstock.inventory.exception.BusinessRuleException;
import com.nexstock.inventory.exception.ResourceNotFoundException;
import com.nexstock.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
@Import(ApiExceptionHandler.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private InventoryService inventoryService;

    @Test
    void entry_returns201CreatedWhenRequestIsValid() throws Exception {
        UUID warehouseId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        StockResponse response = new StockResponse(
            UUID.randomUUID(), warehouseId, "Almacén Principal", productId, 20, LocalDateTime.now()
        );
        when(inventoryService.registerEntry(any(MovementRequest.class))).thenReturn(response);

        MovementRequest request = new MovementRequest(warehouseId, productId, 20, "Entrada inicial");

        mockMvc.perform(post("/api/v1/inventory/entries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.quantity").value(20))
            .andExpect(jsonPath("$.warehouseName").value("Almacén Principal"));
    }

    @Test
    void entry_returns400BadRequestWhenQuantityIsNullOrNegative() throws Exception {
        String invalidJson = """
            {
              "warehouseId": "%s",
              "productId": "%s",
              "quantity": null,
              "description": "Cantidad nula"
            }
            """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mockMvc.perform(post("/api/v1/inventory/entries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors[0].field").value("quantity"));
    }

    @Test
    void exit_returns400WhenStockIsInsufficient() throws Exception {
        when(inventoryService.registerExit(any(MovementRequest.class)))
            .thenThrow(new BusinessRuleException("Insufficient stock in the selected warehouse."));

        MovementRequest request = new MovementRequest(UUID.randomUUID(), UUID.randomUUID(), 50, "Salida");

        mockMvc.perform(post("/api/v1/inventory/exits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Insufficient stock in the selected warehouse."));
    }

    @Test
    void transfer_returns204NoContentWhenValid() throws Exception {
        doNothing().when(inventoryService).transfer(any(TransferRequest.class));

        TransferRequest request = new TransferRequest(
            UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 7, "Transferencia"
        );

        mockMvc.perform(post("/api/v1/inventory/transfers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNoContent());
    }

    @Test
    void getStock_returns400WhenUuidFormatIsInvalid() throws Exception {
        mockMvc.perform(get("/api/v1/inventory/stock")
                .param("warehouseId", "no-es-un-uuid")
                .param("productId", UUID.randomUUID().toString()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Invalid request format or parameter."));
    }

    @Test
    void getStock_returns404WhenStockDoesNotExist() throws Exception {
        UUID warehouseId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        when(inventoryService.getStock(warehouseId, productId))
            .thenThrow(new ResourceNotFoundException("Stock record not found."));

        mockMvc.perform(get("/api/v1/inventory/stock")
                .param("warehouseId", warehouseId.toString())
                .param("productId", productId.toString()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Stock record not found."));
    }
}