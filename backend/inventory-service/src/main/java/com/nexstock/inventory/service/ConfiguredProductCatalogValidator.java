package com.nexstock.inventory.service;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.nexstock.inventory.config.CatalogClientConfig;
import com.nexstock.inventory.exception.BusinessRuleException;
import com.nexstock.inventory.exception.ResourceNotFoundException;

@Component
public class ConfiguredProductCatalogValidator implements ProductCatalogValidator {

    private final RestClient restClient;
    private final CatalogClientConfig config;

    private record CatalogProductStatus(UUID id, boolean active) {}

    public ConfiguredProductCatalogValidator(RestClient catalogRestClient, CatalogClientConfig config) {
        this.restClient = catalogRestClient;
        this.config = config;
    }

    @Override
    public void validateProductExists(UUID productId) {
        if (!config.isValidationEnabled()) {
            return;
        }
        try {
            CatalogProductStatus product = restClient.get()
                .uri(config.getBaseUrl() + config.getProductPath(), productId)
                .retrieve()
                .body(CatalogProductStatus.class);
            if (product == null || !product.active()) {
                throw new BusinessRuleException("Product is inactive in Catalog Service: " + productId);
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Product not found in Catalog Service: " + productId);
        } catch (ResourceAccessException ex) {
            throw new BusinessRuleException("Catalog Service is currently unavailable to validate product: " + productId);
        }
    }
}