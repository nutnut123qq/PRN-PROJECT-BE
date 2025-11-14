package com.se.hub.application.common.constant;

public class PagingValidationMessages {
    
    // Page validation messages
    public static final String PAGE_MIN_VALUE = "Page number must be at least 0";
    
    // Size validation messages
    public static final String SIZE_MIN_VALUE = "Page size must be at least 1";
    public static final String SIZE_MAX_VALUE = "Page size cannot exceed 100";
    
    // Sort validation messages
    public static final String SORT_FIELD_NOT_BLANK = "Sort field cannot be blank";
    public static final String SORT_DIRECTION_NOT_NULL = "Sort direction is required";
    
    private PagingValidationMessages() {
        // Utility class
    }
}

