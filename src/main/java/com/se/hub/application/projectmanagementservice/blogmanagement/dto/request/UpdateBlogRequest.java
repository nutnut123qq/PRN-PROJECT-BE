package com.se.hub.application.projectmanagementservice.blogmanagement.dto.request;

import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogValidationMessages;
import com.se.hub.application.projectmanagementservice.blogmanagement.validator.BlogValidation.ValidCategoryId;
import com.se.hub.application.projectmanagementservice.blogmanagement.validator.BlogValidation.ValidSemester;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateBlogRequest {
    @Size(max = 255, message = BlogValidationMessages.TITLE_MAX_LENGTH)
    private String title;
    
    @Size(max = 10000, message = BlogValidationMessages.CONTENT_MAX_LENGTH)
    private String content;
    
    private String imageUrl;
    
    @ValidCategoryId
    private String categoryId;
    
    @ValidSemester
    private Integer semester;
    
    private Boolean isApproved;
}

