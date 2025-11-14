package com.se.hub.application.projectmanagementservice.exammanagement.mapper;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.AnswerResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.ExamAnswer;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * ExamAnswer mapper interface
 * Maps ExamAnswer entity to AnswerResponse DTO
 */
@Mapper(componentModel = "spring")
public interface ExamAnswerMapper {
    
    AnswerResponse toAnswerResponse(ExamAnswer examAnswer);
    
    List<AnswerResponse> toListAnswerResponse(List<ExamAnswer> examAnswers);
}

