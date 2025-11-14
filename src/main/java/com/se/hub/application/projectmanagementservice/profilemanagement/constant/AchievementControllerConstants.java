package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

public class AchievementControllerConstants {
    
    // Tag constants
    public static final String TAG_NAME = "Achievement Management";
    public static final String TAG_DESCRIPTION = "APIs for managing achievements";
    
    // Operation summaries
    public static final String CREATE_OPERATION_SUMMARY = "Create new achievement";
    public static final String GET_ALL_OPERATION_SUMMARY = "Get all achievements with pagination";
    public static final String GET_BY_ID_OPERATION_SUMMARY = "Get achievement by ID";
    public static final String UPDATE_BY_ID_OPERATION_SUMMARY = "Update achievement by ID";
    public static final String UPDATE_BY_TYPE_OPERATION_SUMMARY = "Update achievement by type";
    public static final String DELETE_BY_ID_OPERATION_SUMMARY = "Delete achievement by ID";
    public static final String DELETE_BY_TYPE_OPERATION_SUMMARY = "Delete achievement by type";
    
    // Operation descriptions
    public static final String CREATE_OPERATION_DESCRIPTION = "Create a new achievement with specified criteria";
    public static final String GET_ALL_OPERATION_DESCRIPTION = "Retrieve all achievements with pagination support";
    public static final String GET_BY_ID_OPERATION_DESCRIPTION = "Retrieve a specific achievement by its unique identifier";
    public static final String UPDATE_BY_ID_OPERATION_DESCRIPTION = "Update an existing achievement by its unique identifier";
    public static final String UPDATE_BY_TYPE_OPERATION_DESCRIPTION = "Update an existing achievement by its type";
    public static final String DELETE_BY_ID_OPERATION_DESCRIPTION = "Delete an achievement by its unique identifier";
    public static final String DELETE_BY_TYPE_OPERATION_DESCRIPTION = "Delete an achievement by its type";
    
    // Response descriptions
    public static final String CREATE_SUCCESS_RESPONSE = "Achievement created successfully";
    public static final String GET_ALL_SUCCESS_RESPONSE = "Achievements retrieved successfully";
    public static final String GET_BY_ID_SUCCESS_RESPONSE = "Achievement retrieved successfully";
    public static final String UPDATE_SUCCESS_RESPONSE = "Achievement updated successfully";
    public static final String DELETE_SUCCESS_RESPONSE = "Achievement deleted successfully";
    public static final String BAD_REQUEST_RESPONSE = "Invalid request data";
    public static final String NOT_FOUND_RESPONSE = "Achievement not found";
    public static final String INTERNAL_ERROR_RESPONSE = "Internal server error";
    
    // Parameter descriptions
    public static final String ID_PARAM_DESCRIPTION = "Unique identifier of the achievement";
    public static final String TYPE_PARAM_DESCRIPTION = "Type of the achievement";
    
    private AchievementControllerConstants() {
        // Utility class
    }
}
