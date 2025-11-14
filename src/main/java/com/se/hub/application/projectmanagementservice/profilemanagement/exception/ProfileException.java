package com.se.hub.application.projectmanagementservice.profilemanagement.exception;

import com.se.hub.application.common.exception.AppException;

/**
 * Custom exception for Profile Management module
 */
public class ProfileException extends AppException {
    
    public ProfileException(String messageCode, String message) {
        super(messageCode, message);
    }
    
    public ProfileException(String messageCode, String message, Throwable cause) {
        super(messageCode, message, cause);
    }
}
