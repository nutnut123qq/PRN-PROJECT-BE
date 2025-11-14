package com.se.hub.application.projectmanagementservice.administration.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePracticalExamRequest {
    
    @NotBlank(message = "Exam ID is required")
    private String examId;
    
    private String content;
}
