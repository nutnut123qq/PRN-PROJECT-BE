package com.se.hub.application.projectmanagementservice.exammanagement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionRequest {
    
    @NotBlank(message = "Question text is required")
    private String questionText;
    
    @NotEmpty(message = "At least one answer is required")
    @Valid
    private List<AnswerRequest> answers;
    
    private String questionType; // SINGLE_CHOICE or MULTIPLE_CHOICE
    
    @NotEmpty(message = "At least one correct answer is required")
    private List<String> correctAnswers; // ["A", "B"] or ["A"]
}

