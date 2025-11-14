package com.se.hub.application.projectmanagementservice.administration.service;

import com.se.hub.application.projectmanagementservice.administration.dto.request.CreatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.PracticalExamResponse;

public interface AdminPracticalExamService {
    
    /**
     * Get practical exam by exam ID
     */
    PracticalExamResponse getPracticalExamByExamId(String examId);
    
    /**
     * Create new practical exam
     */
    PracticalExamResponse createPracticalExam(CreatePracticalExamRequest request);
    
    /**
     * Update existing practical exam
     */
    PracticalExamResponse updatePracticalExam(String examId, UpdatePracticalExamRequest request);
    
    /**
     * Delete practical exam by exam ID
     */
    void deletePracticalExam(String examId);
}
