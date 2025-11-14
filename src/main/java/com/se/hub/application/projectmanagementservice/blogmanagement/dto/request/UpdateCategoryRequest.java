package com.se.hub.application.projectmanagementservice.blogmanagement.dto.request;

import com.se.hub.application.projectmanagementservice.blogmanagement.validator.CategoryValidation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCategoryRequest {
    
    @CategoryValidation.ValidCategoryName
    private String name;
    
    @CategoryValidation.ValidCategoryDescription
    private String description;
}

