package com.se.hub.application.projectmanagementservice.documentmanagement.dto.request;

import com.se.hub.application.projectmanagementservice.documentmanagement.constant.DocumentMessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DocumentRequest {
    @NotBlank(message = DocumentMessageConstants.DOCUMENT_NAME_REQUIRED)
    @Size(max = 200, message = DocumentMessageConstants.DOCUMENT_NAME_MAX_LENGTH)
    private String documentName;

    @Size(max = 1000, message = DocumentMessageConstants.DESCRIPTION_MAX_LENGTH)
    private String descript;

    @Size(max = 50, message = DocumentMessageConstants.SEMESTER_MAX_LENGTH)
    private String semester;

    @Size(max = 100, message = DocumentMessageConstants.MAJOR_MAX_LENGTH)
    private String major;
}

