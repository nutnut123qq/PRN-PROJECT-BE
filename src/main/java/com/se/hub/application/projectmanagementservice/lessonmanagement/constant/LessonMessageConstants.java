package com.se.hub.application.projectmanagementservice.lessonmanagement.constant;

import com.se.hub.application.common.constant.MessageConstant;

public final class LessonMessageConstants {
    private LessonMessageConstants() {
    }

    // Error messages
    public static final String LESSON_NOT_FOUND_MESSAGE = "Lesson not found with id: %s";
    public static final String DOCUMENT_NOT_FOUND_MESSAGE = "Document not found with id: %s";

    // Common messages
    public static final String MESSAGE_SUCCESS = MessageConstant.SUCCESS;
    public static final String MESSAGE_GET_DATA_SUCCESS = MessageConstant.GET_DATA_SUCCESS;
    public static final String MESSAGE_CREATE_DATA_SUCCESS = MessageConstant.CREATE_DATA_SUCCESS;
    public static final String MESSAGE_UPDATE_DATA_SUCCESS = MessageConstant.UPDATE_DATA_SUCCESS;
    public static final String MESSAGE_DELETE_DATA_SUCCESS = MessageConstant.DELETE_DATA_SUCCESS;
    public static final String MESSAGE_INTERNAL_SERVER_ERROR = MessageConstant.INTERNAL_SERVER_ERROR;

    // API response messages
    public static final String API_LESSON_LIST_RETRIEVED = "Lessons retrieved successfully";
    public static final String API_LESSON_RETRIEVED = "Lesson retrieved successfully";
    public static final String API_LESSON_CREATED = "Lesson created successfully";
    public static final String API_LESSON_UPDATED = "Lesson updated successfully";
    public static final String API_LESSON_DELETED = "Lesson deleted successfully";
}

