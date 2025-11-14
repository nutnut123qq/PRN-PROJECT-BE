package com.se.hub.application.projectmanagementservice.administration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCommentResponse {
    private String id;
    private String content;
    private String targetType;
    private String targetId;
    private String userId;
    private String username;
    private String avtUrl;  // Avatar của người comment
    private boolean isDeleted;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
