package com.se.hub.application.projectmanagementservice.administration.mapper;

import com.se.hub.application.projectmanagementservice.administration.dto.response.PracticalExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.PracticalExam;
import org.mapstruct.Mapper;

/**
 * Admin PracticalExam mapper interface
 * Maps PracticalExam entity to administration PracticalExamResponse DTO
 */
@Mapper(componentModel = "spring")
public interface AdminPracticalExamMapper {
    
    PracticalExamResponse toPracticalExamResponse(PracticalExam practicalExam);
}

