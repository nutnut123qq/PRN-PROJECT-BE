package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

public class ProfileValidationMessages {
    
    // User validation messages
    public static final String USER_NOT_NULL = "User is required";
    
    // Full name validation messages
    public static final String FULL_NAME_NOT_BLANK = "Full name cannot be blank";
    public static final String FULL_NAME_SIZE = "Full name must be between 2 and 100 characters";
    public static final String FULL_NAME_SIZE_INVALID = "Full name must be between 2 and 100 characters";
    public static final String FULL_NAME_PATTERN_INVALID = "Full name must be between 2 and 100 characters";
    
    // Date of birth validation messages
    public static final String DATE_OF_BIRTH_NOT_NULL = "Date of birth is required";
    public static final String DATE_OF_BIRTH_PAST = "Date of birth must be in the past";
    public static final String DATE_OF_BIRTH_MIN_AGE = "User must be at least 13 years old";
    
    // Gender validation messages
    public static final String GENDER_NOT_NULL = "Gender is required";
    
    // Bio validation messages
    public static final String BIO_SIZE = "Bio must not exceed 500 characters";
    
    // User ID validation messages
    public static final String USER_ID_NOT_BLANK = "User ID cannot be blank";

    //email
    public static final String EMAIL_INVALID_FORMAT = "Email invalid format";
    public static final String EMAIL_SIZE_INVALID = "Email size invalid";

    //avatar url
    public static final String AVATAR_URL_SIZE_INVALID = "Avatar URL size invalid";
    public static final String AVATAR_URL_PATTERN_INVALID = "Avatar URL pattern invalid";
    //bio
    public static final String BIO_SIZE_INVALID = "Bio must not exceed 500 characters";
    //address
    public static final String ADDRESS_SIZE_INVALID = "Address must not exceed 255 characters";
    //website
    public static final String WEBSITE_SIZE_INVALID = "Website URL must not exceed 500 characters";
    public static final String WEBSITE_PATTERN_INVALID = "Website URL pattern invalid";
    
    //major
    public static final String MAJOR_SIZE_INVALID = "Major must not exceed 100 characters";
    
    //username
    public static final String USERNAME_SIZE_INVALID = "Username must not exceed 50 characters";
    
    //github
    public static final String GITHUB_SIZE_INVALID = "GitHub URL must not exceed 500 characters";
    public static final String GITHUB_PATTERN_INVALID = "GitHub URL pattern invalid";
    
    //web
    public static final String WEB_SIZE_INVALID = "Web URL must not exceed 500 characters";
    public static final String WEB_PATTERN_INVALID = "Web URL pattern invalid";
    
    private ProfileValidationMessages() {
        // Utility class
    }
}