package com.nexstock.catalog.mapper;

import com.nexstock.catalog.dto.CategoryRequest;
import com.nexstock.catalog.dto.CategoryResponse;
import com.nexstock.catalog.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public Category toEntity(CategoryRequest request) {
        return new Category(
            request.name().trim(),
            request.description() == null ? null : request.description().trim()
        );
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            category.isActive(),
            category.getCreatedAt()
        );
    }
}
