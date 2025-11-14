package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

/**
 * UserStats validation limits
 */
public final class UserStatsValidationLimits {
    
    // Points validation limits
    public static final int POINTS_MIN = 0;
    public static final int POINTS_MAX = 999999;
    
    // Exams done validation limits
    public static final int EXAMS_DONE_MIN = 0;
    public static final int EXAMS_DONE_MAX = 9999;
    
    // Comment count validation limits
    public static final int COMMENT_COUNT_MIN = 0;
    public static final int COMMENT_COUNT_MAX = 99999;
    
    // Documents uploaded validation limits
    public static final int DOCS_UPLOADED_MIN = 0;
    public static final int DOCS_UPLOADED_MAX = 9999;
    
    // Posts uploaded validation limits
    public static final int POSTS_UPLOADED_MIN = 0;
    public static final int POSTS_UPLOADED_MAX = 9999;
    
    // Posts shared validation limits
    public static final int POSTS_SHARED_MIN = 0;
    public static final int POSTS_SHARED_MAX = 99999;
    
    private UserStatsValidationLimits() {
    }
}