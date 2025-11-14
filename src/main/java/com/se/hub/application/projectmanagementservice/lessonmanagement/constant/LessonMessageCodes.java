package com.se.hub.application.projectmanagementservice.lessonmanagement.constant;

import com.se.hub.application.common.constant.MessageCodeConstant;

public final class LessonMessageCodes {
    private LessonMessageCodes() {
    }

    public static final String SUCCESS = MessageCodeConstant.M001_SUCCESS;
    public static final String INVALID_REQUEST = MessageCodeConstant.M008_BAD_REQUEST;
    public static final String NOT_FOUND = MessageCodeConstant.M003_NOT_FOUND;
    public static final String INTERNAL_SERVER_ERROR = MessageCodeConstant.M009_INTERNAL_SERVER_ERROR;

    public static final String LESSON_NOT_FOUND = "LESSON_NOT_FOUND";
    public static final String DOCUMENT_NOT_FOUND = "DOCUMENT_NOT_FOUND";
    
    public static final String LESSON_LIST_SUCCESS = "LESSON_LIST_SUCCESS";
    public static final String LESSON_GET_SUCCESS = "LESSON_GET_SUCCESS";
    public static final String LESSON_CREATE_SUCCESS = "LESSON_CREATE_SUCCESS";
    public static final String LESSON_UPDATE_SUCCESS = "LESSON_UPDATE_SUCCESS";
    public static final String LESSON_DELETE_SUCCESS = "LESSON_DELETE_SUCCESS";
}

