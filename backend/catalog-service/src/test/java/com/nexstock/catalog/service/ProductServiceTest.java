package com.nexstock.catalog.service;

import com.nexstock.catalog.dto.ProductRequest;
import com.nexstock.catalog.entity.Category;
import com.nexstock.catalog.entity.Product;
import com.nexstock.catalog.exception.BusinessException;
import com.nexstock.catalog.mapper.ProductMapper;
import com.nexstock.catalog.repository.CategoryRepository;
import com.nexstock.catalog.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    @Mock ProductRepository productRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock ProductMapper mapper;
    @InjectMocks ProductService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createShouldRejectDuplicatedSku() {
        UUID categoryId = UUID.randomUUID();
        ProductRequest request = new ProductRequest(
            "SKU-1", "Producto", null,
            new BigDecimal("10.00"), new BigDecimal("15.00"), categoryId
        );

        when(productRepository.existsBySkuIgnoreCase("SKU-1")).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.create(request));
        verify(productRepository, never()).save(any(Product.class));
    }
}
