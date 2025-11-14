package com.se.hub.application.projectmanagementservice.exammanagement.constant;

/**
 * Response code constants for SubjectCode Management API responses
 */
public final class SubjectCodeMessageCodeConstant {
    
    // HTTP Response Codes
    public static final String RESPONSE_CODE_200 = "200";
    public static final String RESPONSE_CODE_400 = "400";
    public static final String RESPONSE_CODE_404 = "404";
    
    // Message Codes for GenericResponse
    public static final String SUBJECT_CODE_CREATED = "SUBJECT_CODE_CREATED";
    public static final String SUBJECT_CODE_UPDATED = "SUBJECT_CODE_UPDATED";
    public static final String SUBJECT_CODE_DELETED = "SUBJECT_CODE_DELETED";
    public static final String SUBJECT_CODE_RETRIEVED = "SUBJECT_CODE_RETRIEVED";
    public static final String SUBJECT_CODE_LIST_RETRIEVED = "SUBJECT_CODE_LIST_RETRIEVED";
    public static final String EXAMS_BY_SUBJECT_CODE_RETRIEVED = "EXAMS_BY_SUBJECT_CODE_RETRIEVED";
    
    private SubjectCodeMessageCodeConstant() {
        // Utility class - prevent instantiation
    }
}


