package com.nexstock.inventory.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransferRequest(
    @NotNull UUID sourceWarehouseId,
    @NotNull UUID destinationWarehouseId,
    @NotNull UUID productId,
    @NotNull @Positive Integer quantity,
    @Size(max = 500) String description
) {}