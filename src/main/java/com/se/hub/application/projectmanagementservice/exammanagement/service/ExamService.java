package com.se.hub.application.projectmanagementservice.exammanagement.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.ExamResponse;

import java.util.List;

public interface ExamService {
    
    /**
     * Get all exams with optional filtering by exam type and search text
     */
    PagingResponse<ExamResponse> getAllExams(String examType, String searchText, PagingRequest pagingRequest);
    
    /**
     * Get exam by ID
     */
    ExamResponse getExamById(String id);
    
    /**
     * Submit exam and increment user stats
     * @param examId Exam ID
     * @param userId User ID
     * @param score Exam score
     */
    void submitExam(String examId, String userId, int score);
    
    /**
     * Get related practical exams for an exam (match by major or semester)
     */
    List<ExamResponse> getRelatedPracticalExams(String examId, int limit);
    
    /**
     * Get related final exams for an exam (match by major or semester)
     */
    List<ExamResponse> getRelatedFinalExams(String examId, int limit);
    
    /**
     * Create new exam (User creates - pending approval)
     */
    ExamResponse createExam(com.se.hub.application.projectmanagementservice.administration.dto.request.CreateExamRequest request);
}

