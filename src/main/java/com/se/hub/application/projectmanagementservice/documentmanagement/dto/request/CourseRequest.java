package com.se.hub.application.projectmanagementservice.documentmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseRequest {
    @NotBlank
    private String courseName;

    @NotBlank
    private String specialization;

    @NotNull
    private Integer semester;

    @NotNull
    private Integer year;

    private String description;
}

