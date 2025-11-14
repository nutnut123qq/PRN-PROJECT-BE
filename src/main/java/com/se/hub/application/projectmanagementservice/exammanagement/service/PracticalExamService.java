package com.se.hub.application.projectmanagementservice.exammanagement.service;

import com.se.hub.application.projectmanagementservice.administration.dto.request.CreatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.PracticalExamResponse;

public interface PracticalExamService {
    
    /**
     * Get practical exam by exam ID
     */
    PracticalExamResponse getPracticalExamByExamId(String examId);
    
    /**
     * Create new practical exam (User endpoint - requires ownership check)
     */
    PracticalExamResponse createPracticalExam(CreatePracticalExamRequest request);
}

