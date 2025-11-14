package com.se.hub.application.projectmanagementservice.exammanagement.mapper;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.PracticalExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.PracticalExam;
import org.mapstruct.Mapper;

/**
 * PracticalExam mapper interface
 * Maps PracticalExam entity to PracticalExamResponse DTO
 */
@Mapper(componentModel = "spring")
public interface PracticalExamMapper {
    
    PracticalExamResponse toPracticalExamResponse(PracticalExam practicalExam);
}

