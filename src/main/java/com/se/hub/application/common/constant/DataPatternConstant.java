package com.se.hub.application.common.constant;

/**
 * Data Pattern constant
 */
public final class DataPatternConstant {
    public static final String DATE_TIME_FORMAT_MILLISECOND = "yyyy-MM-dd HH:mm:ss.SSS";
    public static final String SYSTEM_CREATED = "SYSTEM";
    public static final String TIME_ZONE = "UTC";
    
    // Profile validation patterns
    // Allow letters (including Vietnamese), numbers, spaces, and common name characters
    public static final String FULL_NAME_PATTERN = "^[a-zA-Z0-9\\s\\u00C0-\\u1EF9]+$";
    public static final String PHONE_NUMBER_PATTERN = "^[0-9]{10,11}$";
    public static final String EMAIL_PATTERN = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    public static final String URL_PATTERN = "^(https?://)?[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+$";
    
    private DataPatternConstant() {
    }
}
