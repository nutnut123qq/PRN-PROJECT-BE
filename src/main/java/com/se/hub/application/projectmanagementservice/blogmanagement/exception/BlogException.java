package com.se.hub.application.projectmanagementservice.blogmanagement.exception;

import com.se.hub.application.common.exception.AppException;

public class BlogException extends AppException {
    public BlogException(BlogErrorCode errorCode, Object... args) {
        super(errorCode.getCode(), errorCode.formatMessage(args));
    }

    public BlogException(BlogErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode.getCode(), errorCode.formatMessage(args), cause);
    }
}

