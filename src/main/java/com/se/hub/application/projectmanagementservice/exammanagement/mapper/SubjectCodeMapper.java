package com.se.hub.application.projectmanagementservice.exammanagement.mapper;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.SubjectCodeResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * SubjectCode mapper interface
 * Maps SubjectCode entity to SubjectCodeResponse DTO
 */
@Mapper(componentModel = "spring")
public interface SubjectCodeMapper {
    
    SubjectCodeResponse toSubjectCodeResponse(SubjectCode subjectCode);
    
    List<SubjectCodeResponse> toListSubjectCodeResponse(List<SubjectCode> subjectCodes);
}


