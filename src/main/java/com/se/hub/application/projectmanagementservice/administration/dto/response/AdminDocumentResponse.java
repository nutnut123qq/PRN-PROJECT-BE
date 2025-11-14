package com.se.hub.application.projectmanagementservice.administration.dto.response;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.SubjectCodeResponse;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AdminDocumentResponse {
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
    
    // File information
    private String filePath;
    private String fileType;
    private Long fileSize;
    private String fileUrl;  // Full URL to access file
    
    // Approval status
    private Boolean isApproved;
}
