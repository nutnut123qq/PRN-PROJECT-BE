package com.se.hub.application.projectmanagementservice.usermanagement.constant;

import com.se.hub.application.common.constant.MessageCodeConstant;

public class UserConstant {
    public static final String USER_NOT_FOUND = "User is not found.";
    public static final String TOKEN_EXPIRED = "Token has expired";
    public static final String TOKEN_INVALID = "Invalid token";
    public static final String USER_CREATED_SUCCESS = "User created successfully";
    public static final String TOKEN_RENEWED_SUCCESS = "Token renewed successfully";
    public static final String USER_INFO_RETRIEVED_SUCCESS = "User information retrieved successfully";
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String SIGNUP_SUCCESS = "Signup successful";
    public static final String INVALID_PASSWORD = "Invalid password";
    public static final String USER_INACTIVE = "User is inactive";
    public static final String PASSWORD_MISMATCH = "Password and confirmation do not match";
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String USERNAME_ALREADY_EXISTS = "Username already exists";
    
    // Message codes
    public static final String USER_NOT_FOUND_CODE = MessageCodeConstant.M003_NOT_FOUND;
    public static final String TOKEN_EXPIRED_CODE = MessageCodeConstant.M021_INVALID_TOKEN;
    public static final String TOKEN_INVALID_CODE = MessageCodeConstant.M021_INVALID_TOKEN;
    public static final String USER_CREATED_SUCCESS_CODE = MessageCodeConstant.M001_SUCCESS;
    public static final String TOKEN_RENEWED_SUCCESS_CODE = MessageCodeConstant.M001_SUCCESS;
    public static final String USER_INFO_RETRIEVED_SUCCESS_CODE = MessageCodeConstant.M001_SUCCESS;
    public static final String LOGIN_SUCCESS_CODE = MessageCodeConstant.M001_SUCCESS;
    public static final String SIGNUP_SUCCESS_CODE = MessageCodeConstant.M001_SUCCESS;
    public static final String INVALID_PASSWORD_CODE = MessageCodeConstant.M021_INVALID_TOKEN;
    public static final String USER_INACTIVE_CODE = "M022_USER_INACTIVE";
    public static final String PASSWORD_MISMATCH_CODE = "M023_PASSWORD_MISMATCH";
    public static final String EMAIL_ALREADY_EXISTS_CODE = "M024_EMAIL_EXISTS";
    public static final String USERNAME_ALREADY_EXISTS_CODE = "M025_USERNAME_EXISTS";
}
