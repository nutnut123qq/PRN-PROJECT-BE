package com.se.hub.application.projectmanagementservice.blogmanagement.constant;

import com.se.hub.application.common.constant.MessageConstant;

public final class CategoryMessageConstants {
    private CategoryMessageConstants() {
    }

    // Common messages
    public static final String MESSAGE_GET_DATA_SUCCESS = MessageConstant.GET_DATA_SUCCESS;
    public static final String MESSAGE_CREATE_DATA_SUCCESS = MessageConstant.CREATE_DATA_SUCCESS;
    public static final String MESSAGE_UPDATE_DATA_SUCCESS = MessageConstant.UPDATE_DATA_SUCCESS;
    public static final String MESSAGE_DELETE_DATA_SUCCESS = MessageConstant.DELETE_DATA_SUCCESS;
    public static final String MESSAGE_INTERNAL_SERVER_ERROR = MessageConstant.INTERNAL_SERVER_ERROR;

    // API response descriptions
    public static final String API_CATEGORY_CREATED = "Category created successfully";
    public static final String API_CATEGORY_UPDATED = "Category updated successfully";
    public static final String API_CATEGORY_DELETED = "Category deleted successfully";
    public static final String API_CATEGORY_RETRIEVED = "Category retrieved successfully";
    public static final String API_CATEGORIES_RETRIEVED = "Categories retrieved successfully";
    public static final String API_INVALID_CATEGORY_ID = "Invalid category ID";
    public static final String API_CATEGORY_NOT_FOUND = "Category not found";
    public static final String API_INVALID_REQUEST_PARAMETERS = "Invalid request parameters";

    // Error messages
    public static final String CATEGORY_NOT_FOUND_MESSAGE = "Category not found with id: %s";
    public static final String CATEGORY_NAME_DUPLICATED_MESSAGE = "Category with name '%s' already exists";
}

