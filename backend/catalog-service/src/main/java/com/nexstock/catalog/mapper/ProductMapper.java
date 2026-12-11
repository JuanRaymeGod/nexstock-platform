
package com.nexstock.catalog.mapper;

import com.nexstock.catalog.dto.ProductRequest;
import com.nexstock.catalog.dto.ProductResponse;
import com.nexstock.catalog.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request) {
        Product product = Product.create();
        updateEntity(product, request);
        return product;
    }

    public void updateEntity(Product product, ProductRequest request) {
        product.setSku(request.sku().trim());
        product.setName(request.name().trim());

        product.setDescription(
            request.description() == null
                ? null
                : request.description().trim()
        );

        product.setPurchasePrice(request.purchasePrice());
        product.setSalePrice(request.salePrice());
        product.setCategoryId(request.categoryId());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getSku(),
            product.getName(),
            product.getDescription(),
            product.getPurchasePrice(),
            product.getSalePrice(),
            product.getCategoryId(),
            product.isActive(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
}
