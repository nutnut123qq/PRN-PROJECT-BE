package com.se.hub.application.projectmanagementservice.blogmanagement.service;

import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.CategoryResponse;
import java.util.List;

public interface CategoryService {

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(String id);

    CategoryResponse createCategory(CreateCategoryRequest request);

    CategoryResponse updateCategory(String id, UpdateCategoryRequest request);

    void deleteCategory(String id);
}
