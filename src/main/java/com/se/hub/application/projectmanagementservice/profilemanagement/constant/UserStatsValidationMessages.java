package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

public class UserStatsValidationMessages {
    
    // Profile validation messages
    public static final String PROFILE_NOT_NULL = "Profile is required";
    
    // Points validation messages
    public static final String POINTS_NOT_NULL = "Points is required";
    public static final String POINTS_MIN_VALUE = "Points must be at least " + UserStatsValidationLimits.POINTS_MIN;
    public static final String POINTS_MAX_VALUE = "Points cannot exceed " + UserStatsValidationLimits.POINTS_MAX;
    
    // Exams done validation messages
    public static final String EXAMS_DONE_NOT_NULL = "Exams done is required";
    public static final String EXAMS_DONE_MIN_VALUE = "Exams done must be at least " + UserStatsValidationLimits.EXAMS_DONE_MIN;
    public static final String EXAMS_DONE_MAX_VALUE = "Exams done cannot exceed " + UserStatsValidationLimits.EXAMS_DONE_MAX;
    
    // Comment count validation messages
    public static final String CMT_COUNT_NOT_NULL = "Comment count is required";
    public static final String CMT_COUNT_MIN_VALUE = "Comment count must be at least " + UserStatsValidationLimits.COMMENT_COUNT_MIN;
    public static final String CMT_COUNT_MAX_VALUE = "Comment count cannot exceed " + UserStatsValidationLimits.COMMENT_COUNT_MAX;
    
    // Docs uploaded validation messages
    public static final String DOCS_UPLOADED_NOT_NULL = "Docs uploaded is required";
    public static final String DOCS_UPLOADED_MIN_VALUE = "Docs uploaded must be at least " + UserStatsValidationLimits.DOCS_UPLOADED_MIN;
    public static final String DOCS_UPLOADED_MAX_VALUE = "Docs uploaded cannot exceed " + UserStatsValidationLimits.DOCS_UPLOADED_MAX;
    
    // Posts uploaded validation messages
    public static final String POSTS_UPLOADED_NOT_NULL = "Posts uploaded is required";
    public static final String POSTS_UPLOADED_MIN_VALUE = "Posts uploaded must be at least " + UserStatsValidationLimits.POSTS_UPLOADED_MIN;
    public static final String POSTS_UPLOADED_MAX_VALUE = "Posts uploaded cannot exceed " + UserStatsValidationLimits.POSTS_UPLOADED_MAX;
    
    // Post shared validation messages
    public static final String POST_SHARED_NOT_NULL = "Post shared is required";
    public static final String POST_SHARED_MIN_VALUE = "Post shared must be at least " + UserStatsValidationLimits.POSTS_SHARED_MIN;
    public static final String POST_SHARED_MAX_VALUE = "Post shared cannot exceed " + UserStatsValidationLimits.POSTS_SHARED_MAX;
    
    private UserStatsValidationMessages() {
        // Utility class
    }
}