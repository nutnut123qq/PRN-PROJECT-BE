package com.se.hub.application.projectmanagementservice.documentmanagement.dto.response;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.SubjectCodeResponse;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class DocumentResponse {
    private String id;
    private String documentName;
    private String descript;
    private String semester;
    private String major;
    private String uploadedBy;
    private String uploaderName;
    private String uploaderEmail;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;

    // SubjectCode information
    private SubjectCodeResponse subjectCode;

    private String filePath;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
    
    // Approval status (for public API, only approved documents are returned)
    private Boolean isApproved;
}

