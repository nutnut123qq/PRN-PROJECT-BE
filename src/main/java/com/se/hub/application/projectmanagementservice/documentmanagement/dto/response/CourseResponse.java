package com.se.hub.application.projectmanagementservice.documentmanagement.dto.response;

import lombok.Data;

@Data
public class CourseResponse {
    private String id;
    private String courseName;
    private String specialization;
    private Integer semester;
    private Integer year;
    private String description;
}

