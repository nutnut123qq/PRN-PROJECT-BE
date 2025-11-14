package com.se.hub.application.projectmanagementservice.blogmanagement.constant;

import com.se.hub.application.common.constant.MessageConstant;

public final class BlogMessageConstants {
    private BlogMessageConstants() {
    }

    // Error messages
    public static final String BLOG_NOT_FOUND_MESSAGE = "Blog not found with id: %s";
    public static final String CATEGORY_NOT_FOUND_MESSAGE = "Category not found with id: %s";
    public static final String RATE_LIMIT_EXCEEDED_MESSAGE = "Rate limit exceeded. Maximum %d votes per minute allowed.";
    public static final String BLOG_APPROVAL_FORBIDDEN_MESSAGE = "You are not allowed to change the blog approval status.";
    public static final String BLOG_NOT_APPROVED_ACCESS_MESSAGE = "You are not allowed to view this blog before it is approved.";
    public static final String CATEGORY_INVALID_MESSAGE = "Category does not exist";
    public static final String SEMESTER_INVALID_MESSAGE = "Semester must be greater than or equal to 1";

    // Common messages
    public static final String MESSAGE_SUCCESS = MessageConstant.SUCCESS;
    public static final String MESSAGE_GET_DATA_SUCCESS = MessageConstant.GET_DATA_SUCCESS;
    public static final String MESSAGE_CREATE_DATA_SUCCESS = MessageConstant.CREATE_DATA_SUCCESS;
    public static final String MESSAGE_UPDATE_DATA_SUCCESS = MessageConstant.UPDATE_DATA_SUCCESS;
    public static final String MESSAGE_DELETE_DATA_SUCCESS = MessageConstant.DELETE_DATA_SUCCESS;
    public static final String MESSAGE_INTERNAL_SERVER_ERROR = MessageConstant.INTERNAL_SERVER_ERROR;

    // API response descriptions
    public static final String API_BLOG_CREATED = "Blog created successfully";
    public static final String API_BLOG_UPDATED = "Blog updated successfully";
    public static final String API_BLOG_DELETED = "Blog deleted successfully";
    public static final String API_BLOG_RETRIEVED = "Blog retrieved successfully";
    public static final String API_BLOGS_RETRIEVED = "Blogs retrieved successfully";
    public static final String API_BLOG_VOTED = "Blog voted successfully";
    public static final String API_BLOG_UNVOTED = "Blog unvoted successfully";
    public static final String API_VOTE_STATS_RETRIEVED = "Vote statistics retrieved successfully";
    public static final String API_INVALID_BLOG_ID = "Invalid blog ID";
    public static final String API_BLOG_NOT_FOUND = "Blog not found";
    public static final String API_INVALID_REQUEST_PARAMETERS = "Invalid request parameters";

    // Rate limiting constants
    public static final int MAX_VOTES_PER_MINUTE_PER_USER = 30;
    public static final long VOTE_RATE_LIMIT_WINDOW_MINUTES = 1L;
    public static final long VOTE_RATE_LIMIT_CACHE_MAX_SIZE = 100_000L;

    // Default flags and counters
    public static final boolean DEFAULT_APPROVAL_STATE = false;
    public static final int INITIAL_COMMENT_COUNT = 0;
    public static final int INITIAL_REACT_COUNT = 0;
    public static final int INITIAL_VIEW_COUNT = 0;
    public static final int MIN_SEMESTER_VALUE = 1;
}

