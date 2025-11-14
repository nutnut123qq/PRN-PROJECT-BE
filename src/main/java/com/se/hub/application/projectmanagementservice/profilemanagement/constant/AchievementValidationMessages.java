package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

public class AchievementValidationMessages {
    
    // Achievement type validation messages
    public static final String ACHIEVEMENT_TYPE_NOT_BLANK = "Achievement type cannot be blank";
    public static final String ACHIEVEMENT_TYPE_NOT_NULL = "Achievement type cannot be null";
    
    // Min exams done validation messages
    public static final String MIN_EXAMS_DONE_NOT_NULL = "Minimum exams done is required";
    public static final String MIN_EXAMS_DONE_MIN_VALUE = "Minimum exams done must be at least " + UserStatsValidationLimits.EXAMS_DONE_MIN;
    public static final String MIN_EXAMS_DONE_MAX_VALUE = "Minimum exams done cannot exceed " + UserStatsValidationLimits.EXAMS_DONE_MAX;
    
    // Min points validation messages
    public static final String MIN_POINTS_NOT_NULL = "Minimum points is required";
    public static final String MIN_POINTS_MIN_VALUE = "Minimum points must be at least " + UserStatsValidationLimits.POINTS_MIN;
    public static final String MIN_POINTS_MAX_VALUE = "Minimum points cannot exceed " + UserStatsValidationLimits.POINTS_MAX;
    
    // Min comment count validation messages
    public static final String MIN_CMT_COUNT_NOT_NULL = "Minimum comment count is required";
    public static final String MIN_CMT_COUNT_MIN_VALUE = "Minimum comment count must be at least " + UserStatsValidationLimits.COMMENT_COUNT_MIN;
    public static final String MIN_CMT_COUNT_MAX_VALUE = "Minimum comment count cannot exceed " + UserStatsValidationLimits.COMMENT_COUNT_MAX;
    
    // Min docs uploaded validation messages
    public static final String MIN_DOCS_UPLOADED_NOT_NULL = "Minimum docs uploaded is required";
    public static final String MIN_DOCS_UPLOADED_MIN_VALUE = "Minimum docs uploaded must be at least " + UserStatsValidationLimits.DOCS_UPLOADED_MIN;
    public static final String MIN_DOCS_UPLOADED_MAX_VALUE = "Minimum docs uploaded cannot exceed " + UserStatsValidationLimits.DOCS_UPLOADED_MAX;
    
    // Min posts uploaded validation messages
    public static final String MIN_POSTS_UPLOADED_NOT_NULL = "Minimum posts uploaded is required";
    public static final String MIN_POSTS_UPLOADED_MIN_VALUE = "Minimum posts uploaded must be at least " + UserStatsValidationLimits.POSTS_UPLOADED_MIN;
    public static final String MIN_POSTS_UPLOADED_MAX_VALUE = "Minimum posts uploaded cannot exceed " + UserStatsValidationLimits.POSTS_UPLOADED_MAX;
    
    // Min post shared validation messages
    public static final String MIN_POST_SHARED_NOT_NULL = "Minimum post shared is required";
    public static final String MIN_POST_SHARED_MIN_VALUE = "Minimum post shared must be at least " + UserStatsValidationLimits.POSTS_SHARED_MIN;
    public static final String MIN_POST_SHARED_MAX_VALUE = "Minimum post shared cannot exceed " + UserStatsValidationLimits.POSTS_SHARED_MAX;
    
    private AchievementValidationMessages() {
        // Utility class
    }
}
