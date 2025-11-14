package com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommentResponse {
    
    String id;
    String userId;
    String username;
    String avtUrl;  // Avatar của người comment
    String targetType;
    String targetId;
    String content;
    boolean isDeleted;
    String parentCommentId;
    List<CommentResponse> replies;
    LocalDateTime createdDate;
    LocalDateTime updatedDate;
    String createdBy;
    String updatedBy;
}

