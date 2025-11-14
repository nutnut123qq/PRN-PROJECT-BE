package com.se.hub.application.projectmanagementservice.administration.dto.request.exam;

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
    private List<QuestionDTO> questions;
}
