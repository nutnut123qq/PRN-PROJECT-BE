package com.se.hub.application.projectmanagementservice.blogmanagement.controller;

import com.se.hub.application.common.controller.BaseController;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.CategoryMessageCodes;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.CategoryMessageConstants;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.CategoryResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Category Management", description = "APIs for managing blog categories")
public class CategoryController extends BaseController {

    private final CategoryService categoryService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Create category", description = "Create a new blog category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_OK, description = CategoryMessageConstants.API_CATEGORY_CREATED),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_BAD_REQUEST, description = CategoryMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = CategoryMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<CategoryResponse>> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        log.info("[CONTROLLER] POST /api/categories - Creating category name={}", request.getName());
        CategoryResponse data = categoryService.createCategory(request);
        return success(data, CategoryMessageCodes.SUCCESS, CategoryMessageConstants.MESSAGE_CREATE_DATA_SUCCESS);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Update category", description = "Update an existing blog category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_OK, description = CategoryMessageConstants.API_CATEGORY_UPDATED),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_BAD_REQUEST, description = CategoryMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_NOT_FOUND, description = CategoryMessageConstants.API_CATEGORY_NOT_FOUND),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = CategoryMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<CategoryResponse>> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        log.info("[CONTROLLER] PUT /api/categories/{} - Updating category", id);
        CategoryResponse data = categoryService.updateCategory(id, request);
        return success(data, CategoryMessageCodes.SUCCESS, CategoryMessageConstants.MESSAGE_UPDATE_DATA_SUCCESS);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Delete category", description = "Delete an existing blog category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_OK, description = CategoryMessageConstants.API_CATEGORY_DELETED),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_NOT_FOUND, description = CategoryMessageConstants.API_CATEGORY_NOT_FOUND),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = CategoryMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<Void>> deleteCategory(@PathVariable String id) {
        log.info("[CONTROLLER] DELETE /api/categories/{} - Deleting category", id);
        categoryService.deleteCategory(id);
        return success(null, CategoryMessageCodes.SUCCESS, CategoryMessageConstants.MESSAGE_DELETE_DATA_SUCCESS);
    }

    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieve list of all blog categories")
    @ApiResponses(value = {
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_OK, description = CategoryMessageConstants.API_CATEGORIES_RETRIEVED),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = CategoryMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<List<CategoryResponse>>> getAllCategories() {
        log.info("[CONTROLLER] GET /api/categories - Getting all categories (public)");
        List<CategoryResponse> data = categoryService.getAllCategories();
        log.info("[CONTROLLER] Returning {} categories", data.size());
        return success(data, CategoryMessageCodes.SUCCESS, CategoryMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category details", description = "Retrieve category detail by identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_OK, description = CategoryMessageConstants.API_CATEGORY_RETRIEVED),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_NOT_FOUND, description = CategoryMessageConstants.API_CATEGORY_NOT_FOUND),
            @ApiResponse(responseCode = CategoryMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = CategoryMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<CategoryResponse>> getCategoryById(@PathVariable String id) {
        log.info("[CONTROLLER] GET /api/categories/{} - Getting category by ID (public)", id);
        CategoryResponse data = categoryService.getCategoryById(id);
        return success(data, CategoryMessageCodes.SUCCESS, CategoryMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
}

