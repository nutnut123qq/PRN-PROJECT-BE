package com.se.hub.application.projectmanagementservice.blogmanagement.constant;

import com.se.hub.application.common.constant.MessageCodeConstant;

public final class CategoryMessageCodes {
    private CategoryMessageCodes() {
    }

    public static final String SUCCESS = MessageCodeConstant.M001_SUCCESS;
    public static final String NOT_FOUND = MessageCodeConstant.M003_NOT_FOUND;
    public static final String INVALID_REQUEST = MessageCodeConstant.M008_BAD_REQUEST;
    public static final String INTERNAL_SERVER_ERROR = MessageCodeConstant.M009_INTERNAL_SERVER_ERROR;
    public static final String FORBIDDEN = MessageCodeConstant.M007_FORBIDDEN;

    public static final String RESPONSE_OK = "200";
    public static final String RESPONSE_CREATED = "201";
    public static final String RESPONSE_NO_CONTENT = "204";
    public static final String RESPONSE_BAD_REQUEST = "400";
    public static final String RESPONSE_NOT_FOUND = "404";
    public static final String RESPONSE_FORBIDDEN = "403";
    public static final String RESPONSE_INTERNAL_SERVER_ERROR = "500";
}

