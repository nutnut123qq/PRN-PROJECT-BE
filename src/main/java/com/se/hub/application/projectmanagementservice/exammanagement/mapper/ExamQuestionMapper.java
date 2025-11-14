package com.se.hub.application.projectmanagementservice.exammanagement.mapper;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.QuestionResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.ExamQuestion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ExamQuestion mapper interface
 * Maps ExamQuestion entity to QuestionResponse DTO
 */
@Mapper(componentModel = "spring", uses = {ExamAnswerMapper.class})
public interface ExamQuestionMapper {
    
    @Mapping(target = "correctAnswers", expression = "java(mapCorrectAnswers(examQuestion.getCorrectAnswers()))")
    @Mapping(source = "answers", target = "answers")
    QuestionResponse toQuestionResponse(ExamQuestion examQuestion);
    
    List<QuestionResponse> toListQuestionResponse(List<ExamQuestion> examQuestions);
    
    default List<String> mapCorrectAnswers(String correctAnswers) {
        if (correctAnswers == null || correctAnswers.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(correctAnswers.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}

