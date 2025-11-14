package com.se.hub.application.projectmanagementservice.interactionmanagement.constant;

/**
 * Response code constants for Interaction Management API responses
 */
public final class InteractionMessageCodeConstant {
    
    // HTTP Response Codes
    public static final String RESPONSE_CODE_200 = "200";
    public static final String RESPONSE_CODE_400 = "400";
    public static final String RESPONSE_CODE_404 = "404";
    public static final String RESPONSE_CODE_403 = "403";
    
    // Comment Message Codes
    public static final String COMMENT_CREATED = "COMMENT_CREATED";
    public static final String COMMENT_UPDATED = "COMMENT_UPDATED";
    public static final String COMMENT_DELETED = "COMMENT_DELETED";
    public static final String COMMENT_RETRIEVED = "COMMENT_RETRIEVED";
    public static final String COMMENTS_RETRIEVED = "COMMENTS_RETRIEVED";
    
    // Reaction Message Codes
    public static final String REACTION_TOGGLED = "REACTION_TOGGLED";
    public static final String REACTION_COUNT_RETRIEVED = "REACTION_COUNT_RETRIEVED";
    
    private InteractionMessageCodeConstant() {
        // Utility class - prevent instantiation
    }
}

