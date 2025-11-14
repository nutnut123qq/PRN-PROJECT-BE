package com.se.hub.application.projectmanagementservice.blogmanagement.service.impl;

import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.CategoryResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Category;
import com.se.hub.application.projectmanagementservice.blogmanagement.exception.CategoryErrorCode;
import com.se.hub.application.projectmanagementservice.blogmanagement.mapper.CategoryMapper;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.CategoryRepository;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.CategoryService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Virtual Thread Best Practice: read-only transactional method with blocking repository calls.
     * Virtual threads yield when awaiting database responses, maintaining high concurrency.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        log.info("[SERVICE] Fetching all categories");
        List<CategoryResponse> categories = categoryRepository.findAll().stream()
                .map(categoryMapper::toCategoryResponse)
                .collect(Collectors.toList());
        log.info("[SERVICE] Found {} categories", categories.size());
        return categories;
    }

    /**
     * Virtual Thread Best Practice: read-only transactional method with blocking repository call.
     */
    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(String id) {
        log.info("[SERVICE] Fetching category by id={}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> CategoryErrorCode.CATEGORY_NOT_FOUND.toException(id));
        return categoryMapper.toCategoryResponse(category);
    }

    /**
     * Virtual Thread Best Practice: write transaction with synchronous JPA operations.
     * Each blocking call yields gracefully on virtual threads.
     */
    @Override
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        log.info("[SERVICE] Creating category name={}", request.getName());
        String normalizedName = normalizeName(request.getName());
        ensureNameIsUnique(normalizedName, null);

        Category category = categoryMapper.toCategory(request);
        Category savedCategory = categoryRepository.save(category);
        log.info("[SERVICE] Created category id={}", savedCategory.getId());
        return categoryMapper.toCategoryResponse(savedCategory);
    }

    /**
     * Virtual Thread Best Practice: write transaction with synchronous JPA operations.
     */
    @Override
    @Transactional
    public CategoryResponse updateCategory(String id, UpdateCategoryRequest request) {
        log.info("[SERVICE] Updating category id={}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> CategoryErrorCode.CATEGORY_NOT_FOUND.toException(id));

        String normalizedName = normalizeName(request.getName());
        ensureNameIsUnique(normalizedName, category.getId());

        categoryMapper.updateCategory(request, category);
        Category updatedCategory = categoryRepository.save(category);
        log.info("[SERVICE] Updated category id={}", updatedCategory.getId());
        return categoryMapper.toCategoryResponse(updatedCategory);
    }

    /**
     * Virtual Thread Best Practice: delete transaction leveraging synchronous repository operations.
     */
    @Override
    @Transactional
    public void deleteCategory(String id) {
        log.info("[SERVICE] Deleting category id={}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> CategoryErrorCode.CATEGORY_NOT_FOUND.toException(id));
        categoryRepository.delete(category);
        log.info("[SERVICE] Deleted category id={}", id);
    }

    private void ensureNameIsUnique(String name, String currentCategoryId) {
        categoryRepository.findByName(name)
                .filter(existingCategory -> currentCategoryId == null || !existingCategory.getId().equals(currentCategoryId))
                .ifPresent(existing -> {
                    throw CategoryErrorCode.CATEGORY_NAME_DUPLICATED.toException(name);
                });
    }

    private String normalizeName(String name) {
        return name.trim();
    }
}

