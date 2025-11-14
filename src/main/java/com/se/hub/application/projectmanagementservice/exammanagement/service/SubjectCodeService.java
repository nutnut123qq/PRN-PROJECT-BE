package com.se.hub.application.projectmanagementservice.exammanagement.service;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.CreateSubjectCodeRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.UpdateSubjectCodeRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.SubjectCodeResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.ExamResponse;

import java.util.List;

public interface SubjectCodeService {
    
    /**
     * Create a new SubjectCode
     */
    SubjectCodeResponse createSubjectCode(CreateSubjectCodeRequest request);
    
    /**
     * Update an existing SubjectCode
     */
    SubjectCodeResponse updateSubjectCode(String id, UpdateSubjectCodeRequest request);
    
    /**
     * Delete a SubjectCode (throws exception if has associated exams)
     */
    void deleteSubjectCode(String id);
    
    /**
     * Get SubjectCode by ID
     */
    SubjectCodeResponse getSubjectCodeById(String id);
    
    /**
     * Get SubjectCodes filtered by semester and major
     * Both parameters are optional - if null, filter is not applied
     */
    List<SubjectCodeResponse> getSubjectCodesBySemesterAndMajor(String semester, String major);
    
    /**
     * Get all Exams associated with a SubjectCode
     */
    List<ExamResponse> getExamsBySubjectCodeId(String subjectCodeId);
}


