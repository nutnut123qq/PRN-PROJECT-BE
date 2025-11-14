package com.se.hub.application.projectmanagementservice.documentmanagement.exception;

import com.se.hub.application.common.exception.AppException;

public class DocumentException extends AppException {
    public DocumentException(String messageCode, String message) {
        super(messageCode, message);
    }

    public DocumentException(String messageCode, String message, Throwable cause) {
        super(messageCode, message, cause);
    }
}
