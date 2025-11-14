package com.se.hub.application.projectmanagementservice.exammanagement.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerResponse {
    
    private String label; // A, B, C, D
    
    private String content;
}

