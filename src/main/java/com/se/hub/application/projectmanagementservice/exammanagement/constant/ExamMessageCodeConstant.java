package com.se.hub.application.projectmanagementservice.exammanagement.constant;

/**
 * Response code constants for Exam Management API responses
 */
public final class ExamMessageCodeConstant {
    
    // HTTP Response Codes
    public static final String RESPONSE_CODE_200 = "200";
    public static final String RESPONSE_CODE_400 = "400";
    public static final String RESPONSE_CODE_401 = "401";
    public static final String RESPONSE_CODE_404 = "404";
    
    // Message Codes for GenericResponse
    public static final String EXAM_LIST_RETRIEVED = "EXAM_LIST_RETRIEVED";
    public static final String EXAM_RETRIEVED = "EXAM_RETRIEVED";
    public static final String EXAM_CREATED = "EXAM_CREATED";
    public static final String EXAM_QUESTIONS_RETRIEVED = "EXAM_QUESTIONS_RETRIEVED";
    public static final String RELATED_PRACTICAL_EXAMS_RETRIEVED = "RELATED_PRACTICAL_EXAMS_RETRIEVED";
    public static final String RELATED_FINAL_EXAMS_RETRIEVED = "RELATED_FINAL_EXAMS_RETRIEVED";
    public static final String EXAM_SUBMITTED = "EXAM_SUBMITTED";
    public static final String PRACTICAL_EXAM_RETRIEVED = "PRACTICAL_EXAM_RETRIEVED";
    
    private ExamMessageCodeConstant() {
        // Utility class - prevent instantiation
    }
}



