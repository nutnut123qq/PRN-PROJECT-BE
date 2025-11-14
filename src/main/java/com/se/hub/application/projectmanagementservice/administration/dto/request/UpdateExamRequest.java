package com.se.hub.application.projectmanagementservice.administration.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateExamRequest {
    
    @NotBlank(message = "Exam type is required")
    @Pattern(regexp = "FINAL|PRACTICAL", message = "Exam type must be FINAL or PRACTICAL")
    private String examType;
    
    @NotBlank(message = "Exam name is required")
    @Size(max = 200, message = "Exam name must not exceed 200 characters")
    private String examName;
    
    @NotBlank(message = "Subject code is required")
    @Size(max = 50, message = "Subject code must not exceed 50 characters")
    private String subjectCode;
    
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String descript;
    
    @Size(max = 50, message = "Semester must not exceed 50 characters")
    private String semester;
    
    @Size(max = 100, message = "Major must not exceed 100 characters")
    private String major;
}
