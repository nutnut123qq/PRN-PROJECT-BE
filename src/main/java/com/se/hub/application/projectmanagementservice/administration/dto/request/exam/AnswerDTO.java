package com.se.hub.application.projectmanagementservice.administration.dto.request.exam;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerDTO {
    
    @NotBlank(message = "Answer label is required")
    private String label; // A, B, C, D
    
    @NotBlank(message = "Answer content is required")
    private String content;
}
