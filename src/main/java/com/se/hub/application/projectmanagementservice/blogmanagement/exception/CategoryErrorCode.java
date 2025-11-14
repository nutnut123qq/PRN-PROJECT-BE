package com.se.hub.application.projectmanagementservice.blogmanagement.exception;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.CategoryMessageConstants;

public enum CategoryErrorCode {
    CATEGORY_NOT_FOUND(MessageCodeConstant.M003_NOT_FOUND, CategoryMessageConstants.CATEGORY_NOT_FOUND_MESSAGE),
    CATEGORY_NAME_DUPLICATED(MessageCodeConstant.M008_BAD_REQUEST, CategoryMessageConstants.CATEGORY_NAME_DUPLICATED_MESSAGE);

    private final String code;
    private final String messageTemplate;

    CategoryErrorCode(String code, String messageTemplate) {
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

    public CategoryException toException(Object... args) {
        return new CategoryException(this, args);
    }
}

