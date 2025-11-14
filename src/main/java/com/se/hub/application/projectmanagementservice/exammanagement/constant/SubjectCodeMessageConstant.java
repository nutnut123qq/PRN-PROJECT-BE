package com.se.hub.application.projectmanagementservice.exammanagement.constant;

/**
 * Message description constants for SubjectCode Management API responses
 */
public final class SubjectCodeMessageConstant {
    
    // Success Messages
    public static final String SUBJECT_CODE_CREATED_SUCCESSFULLY = "SubjectCode created successfully";
    public static final String SUBJECT_CODE_UPDATED_SUCCESSFULLY = "SubjectCode updated successfully";
    public static final String SUBJECT_CODE_DELETED_SUCCESSFULLY = "SubjectCode deleted successfully";
    public static final String SUBJECT_CODE_RETRIEVED_SUCCESSFULLY = "SubjectCode retrieved successfully";
    public static final String SUBJECT_CODE_LIST_RETRIEVED_SUCCESSFULLY = "SubjectCode list retrieved successfully";
    public static final String EXAMS_BY_SUBJECT_CODE_RETRIEVED_SUCCESSFULLY = "Exams by SubjectCode retrieved successfully";
    
    // Error Messages
    public static final String SUBJECT_CODE_NOT_FOUND = "SubjectCode not found";
    public static final String SUBJECT_CODE_ALREADY_EXISTS = "SubjectCode already exists";
    public static final String SUBJECT_CODE_CANNOT_BE_DELETED = "SubjectCode cannot be deleted because it has associated exams";
    public static final String INVALID_REQUEST_PARAMETERS = "Invalid request parameters";
    public static final String INVALID_REQUEST_BODY = "Invalid request body";
    
    private SubjectCodeMessageConstant() {
        // Utility class - prevent instantiation
    }
}


