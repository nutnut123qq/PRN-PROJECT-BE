package com.se.hub.application.projectmanagementservice.documentmanagement.constant;

import com.se.hub.application.common.constant.MessageConstant;

public final class DocumentMessageConstants {
    private DocumentMessageConstants() {
    }

    public static final String DOC_NOT_FOUND_MESSAGE = "Document not found with id: %s";

    public static final String DOCUMENT_NAME_REQUIRED = "Document name is required";
    public static final String DOCUMENT_NAME_MAX_LENGTH = "Document name must be less than 200 characters";
    public static final String DESCRIPTION_MAX_LENGTH = "Description must be less than 1000 characters";
    public static final String SEMESTER_MAX_LENGTH = "Semester must be less than 50 characters";
    public static final String MAJOR_MAX_LENGTH = "Major must be less than 100 characters";

    public static final String MESSAGE_SUCCESS = MessageConstant.SUCCESS;
    public static final String MESSAGE_GET_DATA_SUCCESS = MessageConstant.GET_DATA_SUCCESS;
    public static final String MESSAGE_INTERNAL_SERVER_ERROR = MessageConstant.INTERNAL_SERVER_ERROR;

    public static final String API_DOCUMENTS_RETRIEVED = "Documents retrieved successfully";
    public static final String API_INVALID_COURSE_ID = "Invalid course ID";
    public static final String API_COURSE_NOT_FOUND = "Course not found";
    public static final String API_DOCUMENT_DETAILS_RETRIEVED = "Document details retrieved successfully";
    public static final String API_INVALID_DOCUMENT_ID = "Invalid document ID";
    public static final String API_DOCUMENT_NOT_FOUND = "Document not found";
    public static final String API_SUGGESTED_DOCUMENTS_RETRIEVED = "Suggested documents retrieved successfully";
    public static final String API_LATEST_DOCUMENTS_RETRIEVED = "Latest documents retrieved successfully";
    public static final String API_COURSES_RETRIEVED = "Courses retrieved successfully";
    public static final String API_INVALID_REQUEST_PARAMETERS = "Invalid request parameters";
}

