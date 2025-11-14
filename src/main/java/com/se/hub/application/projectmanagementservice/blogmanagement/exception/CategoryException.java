package com.se.hub.application.projectmanagementservice.blogmanagement.exception;

import com.se.hub.application.common.exception.AppException;

public class CategoryException extends AppException {

    public CategoryException(CategoryErrorCode errorCode, Object... args) {
        super(errorCode.getCode(), errorCode.formatMessage(args));
    }

    public CategoryException(CategoryErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode.getCode(), errorCode.formatMessage(args), cause);
    }
}

