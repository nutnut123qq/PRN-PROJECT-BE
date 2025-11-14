package com.se.hub.application.projectmanagementservice.exammanagement.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateSubjectCodeRequest {
    
    @Size(max = 100, message = "Code must not exceed 100 characters")
    private String code;
    
    @Size(max = 50, message = "Semester must not exceed 50 characters")
    private String semester;
    
    @Size(max = 100, message = "Major must not exceed 100 characters")
    private String major;
}


