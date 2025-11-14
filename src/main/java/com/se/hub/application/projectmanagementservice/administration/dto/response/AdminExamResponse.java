package com.se.hub.application.projectmanagementservice.administration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminExamResponse {
    private String id;
    private String examType;
    private String examName;
    private String subjectCode;
    private String uploadedBy;
    private String uploaderName;
    private String uploaderEmail;
    private String descript;
    private String semester;
    private String major;
    private Boolean isApproved;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
}
