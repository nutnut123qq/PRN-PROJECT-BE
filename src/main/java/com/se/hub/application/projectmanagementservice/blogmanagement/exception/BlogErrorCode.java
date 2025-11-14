package com.se.hub.application.projectmanagementservice.blogmanagement.exception;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageCodes;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageConstants;

public enum BlogErrorCode {
    BLOG_NOT_FOUND(MessageCodeConstant.M003_NOT_FOUND, BlogMessageConstants.BLOG_NOT_FOUND_MESSAGE),
    CATEGORY_NOT_FOUND(MessageCodeConstant.M003_NOT_FOUND, BlogMessageConstants.CATEGORY_NOT_FOUND_MESSAGE),
    APPROVAL_FORBIDDEN(MessageCodeConstant.M007_FORBIDDEN, BlogMessageConstants.BLOG_APPROVAL_FORBIDDEN_MESSAGE),
    BLOG_NOT_APPROVED_ACCESS(MessageCodeConstant.M007_FORBIDDEN, BlogMessageConstants.BLOG_NOT_APPROVED_ACCESS_MESSAGE),
    RATE_LIMIT_EXCEEDED(BlogMessageCodes.RATE_LIMIT_EXCEEDED, BlogMessageConstants.RATE_LIMIT_EXCEEDED_MESSAGE);

    private final String code;
    private final String messageTemplate;

    BlogErrorCode(String code, String messageTemplate) {
        this.code = code;
        this.messageTemplate = messageTemplate;
    }

    public String getCode() {
        return code;
    }

    public String formatMessage(Object... args) {
        if (args == null || args.length == 0) {
            return messageTemplate;
        }
        return String.format(messageTemplate, args);
    }

    public BlogException toException(Object... args) {
        return new BlogException(this, args);
    }
}

