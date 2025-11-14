package com.se.hub.application.projectmanagementservice.interactionmanagement.constant;

/**
 * Message description constants for Interaction Management API responses
 */
public final class InteractionMessageConstant {
    
    // Success Messages - Comments
    public static final String COMMENT_CREATED_SUCCESSFULLY = "Comment created successfully";
    public static final String COMMENT_UPDATED_SUCCESSFULLY = "Comment updated successfully";
    public static final String COMMENT_DELETED_SUCCESSFULLY = "Comment deleted successfully";
    public static final String COMMENT_RETRIEVED_SUCCESSFULLY = "Comment retrieved successfully";
    public static final String COMMENTS_RETRIEVED_SUCCESSFULLY = "Comments retrieved successfully";
    
    // Success Messages - Reactions
    public static final String REACTION_ADDED = "Reaction added";
    public static final String REACTION_REMOVED = "Reaction removed";
    public static final String REACTION_COUNT_RETRIEVED_SUCCESSFULLY = "Reaction count retrieved successfully";
    
    // Error Messages
    public static final String COMMENT_NOT_FOUND = "Comment not found";
    public static final String INVALID_REQUEST_PARAMETERS = "Invalid request parameters";
    public static final String INVALID_REQUEST_BODY = "Invalid request body";
    public static final String FORBIDDEN_OPERATION = "You are not allowed to perform this operation";
    
    private InteractionMessageConstant() {
        // Utility class - prevent instantiation
    }
}

