package com.se.hub.application.projectmanagementservice.documentmanagement.mapper;

import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Document;
import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.DocumentResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.SubjectCodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {
    
    @Autowired
    private SubjectCodeMapper subjectCodeMapper;
    
    public DocumentResponse toDto(Document document) {
        if (document == null)
            return null;
        DocumentResponse dto = new DocumentResponse();
        dto.setId(document.getId());
        dto.setDocumentName(document.getDocumentName());
        dto.setDescript(document.getDescript());
        dto.setSemester(document.getSemester());
        dto.setMajor(document.getMajor());
        dto.setUploadedBy(document.getUploadedBy());
        dto.setCreatedDate(document.getCreatedDate());
        dto.setModifiedDate(document.getUpdatedDate());
        
        // Map SubjectCode if exists
        if (document.getSubjectCode() != null) {
            dto.setSubjectCode(subjectCodeMapper.toSubjectCodeResponse(document.getSubjectCode()));
        }
        
        // Map file information
        dto.setFilePath(document.getFilePath());
        dto.setFileType(document.getFileType());
        dto.setFileSize(document.getFileSize());
        
        // Build file URL if filePath exists
        if (document.getFilePath() != null && !document.getFilePath().isEmpty()) {
            String filename = document.getFilePath().substring(document.getFilePath().lastIndexOf("/") + 1);
            dto.setFileUrl("/api/files/" + filename);
        }
        
        // Set approval status
        dto.setIsApproved(document.getIsApproved());
        
        return dto;
    }
}
