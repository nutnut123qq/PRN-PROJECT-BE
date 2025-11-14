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
public class ExamResponse {
    private String id;
    private String examType;
    private String examName;
    private String subjectCode;
    private String uploadedBy;
    private String descript;
    private String semester;
    private String major;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}

