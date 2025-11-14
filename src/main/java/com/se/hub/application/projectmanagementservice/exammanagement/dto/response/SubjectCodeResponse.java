package com.se.hub.application.projectmanagementservice.exammanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectCodeResponse {
    private String id;
    private String code;
    private String semester;
    private String major;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}


