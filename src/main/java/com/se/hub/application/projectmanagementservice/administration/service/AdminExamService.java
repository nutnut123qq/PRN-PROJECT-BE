package com.se.hub.application.projectmanagementservice.administration.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminExamResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.ExamStatsResponse;

public interface AdminExamService {
    
    /**
     * Get all exams with optional filtering by exam type and search text (Admin only - includes uploader info)
     */
    PagingResponse<AdminExamResponse> getAllExams(String examType, String searchText, PagingRequest pagingRequest);
    
    /**
     * Get exam by ID (Admin only - includes uploader info)
     */
    AdminExamResponse getExamById(String id);
    
    /**
     * Create new exam (Admin only)
     */
    AdminExamResponse createExam(CreateExamRequest request);
    
    /**
     * Update existing exam (Admin only)
     */
    AdminExamResponse updateExam(String id, UpdateExamRequest request);
    
    /**
     * Delete exam by ID (Admin only)
     */
    void deleteExam(String id);
    
    /**
     * Get exam statistics (Admin only)
     */
    ExamStatsResponse getExamStats();
    
    /**
     * Approve/Unapprove an exam by toggling its is_approved status
     *
     * @param id Exam id
     * @return Updated exam response
     */
    AdminExamResponse approveExam(String id);
}
