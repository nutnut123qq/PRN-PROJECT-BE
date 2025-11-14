package com.se.hub.application.projectmanagementservice.exammanagement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaveQuestionsRequest {
    
    @NotEmpty(message = "At least one question is required")
    @Valid
    private List<QuestionRequest> questions;
}

