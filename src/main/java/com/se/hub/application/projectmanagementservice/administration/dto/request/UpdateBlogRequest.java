package com.se.hub.application.projectmanagementservice.administration.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateBlogRequest {
    
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @Size(max = 10000, message = "Content must not exceed 10000 characters")
    private String content;
    
    private String categoryId;
    
    private Integer semester;
    
    private String imageUrl;
    
    private Boolean isApproved;
}
