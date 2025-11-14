package com.se.hub.application.projectmanagementservice.administration.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateDocumentRequest {
    @NotBlank(message = "Document name is required")
    @Size(max = 200, message = "Document name must be less than 200 characters")
    private String documentName;

    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String descript;

    @Size(max = 50, message = "Semester must be less than 50 characters")
    private String semester;

    @Size(max = 100, message = "Major must be less than 100 characters")
    private String major;

    // SubjectCode ID (optional - if provided, semester and major will be auto-filled from SubjectCode)
    private String subjectCodeId;
    
    // File information (optional - only if updating file)
    private String filePath;
    private String fileType;
    private Long fileSize;
}
