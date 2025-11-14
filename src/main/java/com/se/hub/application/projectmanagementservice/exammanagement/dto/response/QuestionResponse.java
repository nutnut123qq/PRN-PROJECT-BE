package com.se.hub.application.projectmanagementservice.exammanagement.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionResponse {
    
    private String id;
    
    private String questionText;
    
    private List<AnswerResponse> answers;
    
    private String questionType; // SINGLE_CHOICE or MULTIPLE_CHOICE
    
    private List<String> correctAnswers; // ["A", "B"] or ["A"]
}

