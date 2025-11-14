package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

public class UserLevelControllerConstants {
    
    // Tag constants
    public static final String TAG_NAME = "User Level Management";
    public static final String TAG_DESCRIPTION = "APIs for managing user levels";
    
    // Operation summaries
    public static final String CREATE_OPERATION_SUMMARY = "Create new user level";
    public static final String GET_ALL_OPERATION_SUMMARY = "Get all user levels with pagination";
    public static final String GET_BY_ID_OPERATION_SUMMARY = "Get user level by ID";
    public static final String UPDATE_BY_ID_OPERATION_SUMMARY = "Update user level by ID";
    public static final String UPDATE_BY_LEVEL_OPERATION_SUMMARY = "Update user level by level name";
    public static final String DELETE_BY_ID_OPERATION_SUMMARY = "Delete user level by ID";
    public static final String DELETE_BY_LEVEL_OPERATION_SUMMARY = "Delete user level by level name";
    
    // Operation descriptions
    public static final String CREATE_OPERATION_DESCRIPTION = "Create a new user level with specified criteria";
    public static final String GET_ALL_OPERATION_DESCRIPTION = "Retrieve all user levels with pagination support";
    public static final String GET_BY_ID_OPERATION_DESCRIPTION = "Retrieve a specific user level by its unique identifier";
    public static final String UPDATE_BY_ID_OPERATION_DESCRIPTION = "Update an existing user level by its unique identifier";
    public static final String UPDATE_BY_LEVEL_OPERATION_DESCRIPTION = "Update an existing user level by its level name";
    public static final String DELETE_BY_ID_OPERATION_DESCRIPTION = "Delete a user level by its unique identifier";
    public static final String DELETE_BY_LEVEL_OPERATION_DESCRIPTION = "Delete a user level by its level name";
    
    // Response descriptions
    public static final String CREATE_SUCCESS_RESPONSE = "User level created successfully";
    public static final String GET_ALL_SUCCESS_RESPONSE = "User levels retrieved successfully";
    public static final String GET_BY_ID_SUCCESS_RESPONSE = "User level retrieved successfully";
    public static final String UPDATE_SUCCESS_RESPONSE = "User level updated successfully";
    public static final String DELETE_SUCCESS_RESPONSE = "User level deleted successfully";
    public static final String BAD_REQUEST_RESPONSE = "Invalid request data";
    public static final String NOT_FOUND_RESPONSE = "User level not found";
    public static final String INTERNAL_ERROR_RESPONSE = "Internal server error";
    
    // Parameter descriptions
    public static final String ID_PARAM_DESCRIPTION = "Unique identifier of the user level";
    public static final String LEVEL_PARAM_DESCRIPTION = "Level name of the user level";
    public static final String PAGING_REQUEST_DESCRIPTION = "Pagination parameters for retrieving user levels";
    
    private UserLevelControllerConstants() {
        // Utility class
    }
}
