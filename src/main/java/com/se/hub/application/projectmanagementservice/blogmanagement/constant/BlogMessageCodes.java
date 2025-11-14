package com.se.hub.application.projectmanagementservice.blogmanagement.constant;

import com.se.hub.application.common.constant.MessageCodeConstant;

public final class BlogMessageCodes {
    private BlogMessageCodes() {
    }

    public static final String SUCCESS = MessageCodeConstant.M001_SUCCESS;
    public static final String INVALID_REQUEST = MessageCodeConstant.M008_BAD_REQUEST;
    public static final String NOT_FOUND = MessageCodeConstant.M003_NOT_FOUND;
    public static final String INTERNAL_SERVER_ERROR = MessageCodeConstant.M009_INTERNAL_SERVER_ERROR;

    public static final String BLOG_NOT_FOUND = "BLOG_NOT_FOUND";
    public static final String RATE_LIMIT_EXCEEDED = "BLOG_RATE_LIMIT_EXCEEDED";

    public static final String RESPONSE_OK = "200";
    public static final String RESPONSE_BAD_REQUEST = "400";
    public static final String RESPONSE_NOT_FOUND = "404";
    public static final String RESPONSE_INTERNAL_SERVER_ERROR = "500";
}

