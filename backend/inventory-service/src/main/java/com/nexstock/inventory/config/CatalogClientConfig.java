package com.nexstock.inventory.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nexstock.catalog")
public class CatalogClientConfig {
    private boolean validationEnabled;
    private String baseUrl = "http://localhost:8082";
    private String productPath = "/api/v1/products/{productId}";

    public boolean isValidationEnabled() { return validationEnabled; }
    public void setValidationEnabled(boolean validationEnabled) { this.validationEnabled = validationEnabled; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getProductPath() { return productPath; }
    public void setProductPath(String productPath) { this.productPath = productPath; }
}
