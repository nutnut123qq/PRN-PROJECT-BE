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
public class ExamSearchResult {
    private String id;
    private String title;
    private String description;
    private Integer duration;
    private Integer totalQuestions;
    private Integer semester;
    private LocalDateTime createdDate;
}
