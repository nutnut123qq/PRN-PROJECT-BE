package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

public class UserLevelValidationMessages {
    
    // Level validation messages
    public static final String LEVEL_NOT_BLANK = "Level cannot be blank";
    public static final String LEVEL_NOT_NULL = "Level cannot be null";
    
    // Min points validation messages
    public static final String MIN_POINTS_NOT_NULL = "Minimum points is required";
    public static final String MIN_POINTS_MIN_VALUE = "Minimum points must be at least " + UserStatsValidationLimits.POINTS_MIN;
    public static final String MIN_POINTS_MAX_VALUE = "Minimum points cannot exceed " + UserStatsValidationLimits.POINTS_MAX;
    
    // Max points validation messages
    public static final String MAX_POINTS_NOT_NULL = "Maximum points is required";
    public static final String MAX_POINTS_MIN_VALUE = "Maximum points must be at least " + UserStatsValidationLimits.POINTS_MIN;
    public static final String MAX_POINTS_MAX_VALUE = "Maximum points cannot exceed " + UserStatsValidationLimits.POINTS_MAX;
    
    // Business logic validation messages
    public static final String MIN_POINTS_GREATER_THAN_MAX = "Minimum points cannot be greater than maximum points";
    
    private UserLevelValidationMessages() {
        // Utility class
    }
}
