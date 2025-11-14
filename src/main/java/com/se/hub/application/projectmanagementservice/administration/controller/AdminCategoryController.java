package com.se.hub.application.projectmanagementservice.administration.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.CategoryResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<GenericResponse<List<CategoryResponse>>> getAllCategories() {
        log.info("[CONTROLLER] GET /api/admin/categories - Getting all categories");
        List<CategoryResponse> data = categoryService.getAllCategories();
        log.info("[CONTROLLER] Returning {} categories", data.size());

        GenericResponse<List<CategoryResponse>> response = GenericResponse.<List<CategoryResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("CATEGORY_LIST_RETRIEVED")
                        .messageDetail("Categories retrieved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<CategoryResponse>> getCategoryById(@PathVariable String id) {
        log.info("[CONTROLLER] GET /api/admin/categories/{} - Getting category by ID", id);
        CategoryResponse data = categoryService.getCategoryById(id);

        GenericResponse<CategoryResponse> response = GenericResponse.<CategoryResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("CATEGORY_RETRIEVED")
                        .messageDetail("Category retrieved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<GenericResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {
        log.info("[CONTROLLER] POST /api/admin/categories - Creating category: {}", request.getName());
        CategoryResponse data = categoryService.createCategory(request);
        log.info("[CONTROLLER] Category created with ID: {}", data.getId());

        GenericResponse<CategoryResponse> response = GenericResponse.<CategoryResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("CATEGORY_CREATED")
                        .messageDetail("Category created successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GenericResponse<CategoryResponse>> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        log.info("[CONTROLLER] PUT /api/admin/categories/{} - Updating category: {}", id, request.getName());
        CategoryResponse data = categoryService.updateCategory(id, request);
        log.info("[CONTROLLER] Category updated successfully");

        GenericResponse<CategoryResponse> response = GenericResponse.<CategoryResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("CATEGORY_UPDATED")
                        .messageDetail("Category updated successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<GenericResponse<Void>> deleteCategory(@PathVariable String id) {
        log.info("[CONTROLLER] DELETE /api/admin/categories/{} - Deleting category", id);
        categoryService.deleteCategory(id);
        log.info("[CONTROLLER] Category deleted successfully");

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("CATEGORY_DELETED")
                        .messageDetail("Category deleted successfully")
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}
