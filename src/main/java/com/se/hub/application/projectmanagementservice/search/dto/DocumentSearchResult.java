package com.se.hub.application.projectmanagementservice.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentSearchResult {
    private String id;
    private String title;
    private String description;
    private String courseName;
    private Integer semester;
    private String uploadedBy;
    private LocalDateTime createdDate;
}
