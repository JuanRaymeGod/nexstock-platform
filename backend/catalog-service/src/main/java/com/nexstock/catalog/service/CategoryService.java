package com.nexstock.catalog.service;

import com.nexstock.catalog.dto.CategoryRequest;
import com.nexstock.catalog.dto.CategoryResponse;
import com.nexstock.catalog.entity.Category;
import com.nexstock.catalog.exception.BusinessException;
import com.nexstock.catalog.exception.ResourceNotFoundException;
import com.nexstock.catalog.mapper.CategoryMapper;
import com.nexstock.catalog.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CategoryService {
    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    public CategoryService(CategoryRepository repository, CategoryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(UUID id) {
        return mapper.toResponse(getCategory(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Ya existe una categoría con ese nombre");
        }
        Category category = mapper.toEntity(request);
        return mapper.toResponse(repository.save(category));
    }

    public CategoryResponse update(UUID id, CategoryRequest request) {
        Category category = getCategory(id);
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessException("Ya existe otra categoría con ese nombre");
        }
        category.setName(name);
        category.setDescription(
            request.description() == null ? null : request.description().trim()
        );
        return mapper.toResponse(repository.save(category));
    }

    public void deactivate(UUID id) {
        Category category = getCategory(id);
        category.setActive(false);
        repository.save(category);
    }

    private Category getCategory(UUID id) {
        return repository.findById(id).orElseThrow(
            () -> new ResourceNotFoundException("Categoría no encontrada: " + id)
        );
    }
}
