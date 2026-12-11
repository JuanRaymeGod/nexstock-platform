package com.nexstock.inventory.service;

import java.util.UUID;

public interface ProductCatalogValidator {
    void validateProductExists(UUID productId);
}
