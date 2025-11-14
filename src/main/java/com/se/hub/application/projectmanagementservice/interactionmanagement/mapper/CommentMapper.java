package com.se.hub.application.projectmanagementservice.interactionmanagement.mapper;

import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response.CommentResponse;
import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Comment;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CommentMapper {
    
    public CommentResponse toResponse(Comment comment) {
        if (comment == null) {
            return null;
        }
        
        return CommentResponse.builder()
                .id(comment.getId())
                .userId(comment.getUser() != null ? comment.getUser().getId() : null)
                .username(getDisplayName(comment.getUser()))
                .avtUrl(comment.getUser() != null && comment.getUser().getProfile() != null 
                        ? comment.getUser().getProfile().getAvtUrl() : null)
                .targetType(comment.getTargetType())
                .targetId(comment.getTargetId())
                .content(comment.getContent())
                .isDeleted(comment.isDeleted())
                .parentCommentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null)
                .createdDate(comment.getCreatedDate())
                .updatedDate(comment.getUpdatedDate())
                .createdBy(comment.getCreatedBy())
                .updatedBy(comment.getUpdatedBy())
                .build();
    }
    
    /**
     * Get display name for user following priority: Full Name → Username → Email
     * @param user User entity
     * @return Display name, never null (returns email if available, otherwise user ID or "Unknown")
     */
    private String getDisplayName(User user) {
        if (user == null) {
            return "Unknown";
        }
        
        Profile profile = user.getProfile();
        if (profile != null) {
            // Priority 1: Full Name
            if (profile.getFullName() != null && !profile.getFullName().trim().isEmpty()) {
                return profile.getFullName().trim();
            }
            // Priority 2: Username (from profile)
            if (profile.getUsername() != null && !profile.getUsername().trim().isEmpty()) {
                return profile.getUsername().trim();
            }
            // Priority 3: Email
            if (profile.getEmail() != null && !profile.getEmail().trim().isEmpty()) {
                return profile.getEmail().trim();
            }
        }
        
        // Fallback: User ID
        return user.getId() != null ? user.getId() : "Unknown";
    }
    
    public CommentResponse toResponseWithReplies(Comment comment, List<Comment> replies) {
        CommentResponse response = toResponse(comment);
        if (response != null && replies != null) {
            response.setReplies(replies.stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList()));
        }
        return response;
    }
}
