package com.se.hub.application.projectmanagementservice.exammanagement.constant;

/**
 * Message description constants for Exam Management API responses
 */
public final class ExamMessageConstant {
    
    // Success Messages
    public static final String EXAMS_RETRIEVED_SUCCESSFULLY = "Exams retrieved successfully";
    public static final String EXAM_RETRIEVED_SUCCESSFULLY = "Exam retrieved successfully";
    public static final String EXAM_CREATED_SUCCESSFULLY = "Exam created successfully";
    public static final String QUESTIONS_RETRIEVED_SUCCESSFULLY = "Questions retrieved successfully";
    public static final String RELATED_EXAMS_RETRIEVED_SUCCESSFULLY = "Related exams retrieved successfully";
    public static final String EXAM_SUBMITTED_SUCCESSFULLY = "Exam submitted successfully";
    public static final String PRACTICAL_EXAM_RETRIEVED_SUCCESSFULLY = "Practical exam retrieved successfully";
    
    // Error Messages
    public static final String EXAM_NOT_FOUND = "Exam not found";
    public static final String EXAM_OR_USER_NOT_FOUND = "Exam or User not found";
    public static final String INVALID_REQUEST_PARAMETERS = "Invalid request parameters";
    public static final String INVALID_REQUEST_BODY = "Invalid request body";
    
    private ExamMessageConstant() {
        // Utility class - prevent instantiation
    }
}

