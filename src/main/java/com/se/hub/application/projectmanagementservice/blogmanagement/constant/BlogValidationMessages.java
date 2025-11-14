package com.se.hub.application.projectmanagementservice.blogmanagement.constant;

public final class BlogValidationMessages {

    // Title validation
    public static final String TITLE_REQUIRED = "Title is required";
    public static final String TITLE_MAX_LENGTH = "Title must not exceed 255 characters";

    // Content validation
    public static final String CONTENT_REQUIRED = "Content is required";
    public static final String CONTENT_MAX_LENGTH = "Content must not exceed 10000 characters";

    // Vote validation
    public static final String VOTE_TYPE_REQUIRED = "Vote type is required";

    // Paging validation (controller level)
    public static final String PAGE_MIN_VALUE = "Page must be at least 1";
    public static final String SIZE_MIN_VALUE = "Size must be at least 1";
    public static final String SIZE_MAX_VALUE = "Size cannot exceed 100";

    // Default values
    public static final String UNKNOWN_DISPLAY_NAME = "Unknown";

    private BlogValidationMessages() {
        // Utility class
    }
}


