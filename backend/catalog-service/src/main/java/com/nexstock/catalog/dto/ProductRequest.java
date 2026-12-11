package com.nexstock.catalog.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
    @NotBlank(message = "El SKU es obligatorio")
    @Size(max = 50)
    String sku,

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    String name,

    @Size(max = 500)
    String description,

    @NotNull(message = "El precio de compra es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio de compra no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    BigDecimal purchasePrice,

    @NotNull(message = "El precio de venta es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio de venta no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    BigDecimal salePrice,

    @NotNull(message = "Debe seleccionar una categoría")
    UUID categoryId
) {}
