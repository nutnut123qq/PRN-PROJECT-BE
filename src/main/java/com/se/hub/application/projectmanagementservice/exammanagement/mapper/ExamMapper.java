package com.se.hub.application.projectmanagementservice.exammanagement.mapper;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.ExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Exam mapper interface
 * Maps Exam entity to ExamResponse DTO
 */
@Mapper(componentModel = "spring")
public interface ExamMapper {
    
    @Mapping(source = "subjectCode.code", target = "subjectCode")
    ExamResponse toExamResponse(Exam exam);
    
    @Mapping(source = "subjectCode.code", target = "subjectCode")
    List<ExamResponse> toListExamResponse(List<Exam> exams);
}

