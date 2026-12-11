package com.nexstock.catalog.service;

import com.nexstock.catalog.dto.ProductRequest;
import com.nexstock.catalog.dto.ProductResponse;
import com.nexstock.catalog.entity.Product;
import com.nexstock.catalog.exception.BusinessException;
import com.nexstock.catalog.exception.ResourceNotFoundException;
import com.nexstock.catalog.mapper.ProductMapper;
import com.nexstock.catalog.repository.CategoryRepository;
import com.nexstock.catalog.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper mapper;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductMapper mapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(
            String search, UUID categoryId, Boolean active, Pageable pageable) {
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) ->
                cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("sku")), pattern)
                )
            );
        }
        if (categoryId != null) {
            spec = spec.and((root, query, cb) ->
                cb.equal(root.get("categoryId"), categoryId)
            );
        }
        if (active != null) {
            spec = spec.and((root, query, cb) ->
                cb.equal(root.get("active"), active)
            );
        }

        return productRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        return mapper.toResponse(getProduct(id));
    }

    public ProductResponse create(ProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new BusinessException("El SKU ya se encuentra registrado");
        }
        ensureCategoryExists(request.categoryId());

        Product product = mapper.toEntity(request);
        return mapper.toResponse(productRepository.save(product));
    }

    public ProductResponse update(UUID id, ProductRequest request) {
        Product product = getProduct(id);
        String sku = request.sku().trim();

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new BusinessException("El SKU pertenece a otro producto");
        }
        ensureCategoryExists(request.categoryId());

        mapper.updateEntity(product, request);
        return mapper.toResponse(productRepository.save(product));
    }

    public void deactivate(UUID id) {
        Product product = getProduct(id);
        product.setActive(false);
        productRepository.save(product);
    }

    private Product getProduct(UUID id) {
        return productRepository.findById(id).orElseThrow(
            () -> new ResourceNotFoundException("Producto no encontrado: " + id)
        );
    }

    private void ensureCategoryExists(UUID categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Categoría no encontrada: " + categoryId);
        }
    }
}
