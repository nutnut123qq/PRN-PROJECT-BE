package com.se.hub.application.projectmanagementservice.interactionmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateCommentRequest {
    
    @NotBlank(message = "Target type is required")
    String targetType;
    
    @NotBlank(message = "Target ID is required")
    String targetId;
    
    @NotBlank(message = "Content is required")
    String content;
    
    String parentCommentId;
}

