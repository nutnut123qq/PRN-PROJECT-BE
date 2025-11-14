package com.se.hub.application.projectmanagementservice.blogmanagement.mapper;

import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateCategoryRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.CategoryResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Category;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CategoryMapper {
    
    public CategoryResponse toCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdDate(category.getCreatedDate())
                .updatedDate(category.getUpdatedDate())
                .build();
    }
    
    public Category toCategory(CreateCategoryRequest request) {
        return Category.builder()
                .name(StringUtils.trimWhitespace(request.getName()))
                .description(normalizeDescription(request.getDescription()))
                .build();
    }

    public void updateCategory(UpdateCategoryRequest request, Category category) {
        category.setName(StringUtils.trimWhitespace(request.getName()));
        category.setDescription(normalizeDescription(request.getDescription()));
    }

    private String normalizeDescription(String description) {
        if (!StringUtils.hasText(description)) {
            return null;
        }
        return description.trim();
    }
}
