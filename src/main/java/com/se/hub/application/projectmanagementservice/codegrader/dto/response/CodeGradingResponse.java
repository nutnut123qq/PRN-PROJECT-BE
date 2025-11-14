package com.se.hub.application.projectmanagementservice.codegrader.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodeGradingResponse {
    
    private String repositoryUrl;
    private List<String> selectedFiles;
    private List<CriteriaEvaluation> criteriaEvaluations;
    private FolderStructureEvaluation folderStructureEvaluation;
    private String overallGrade;
    private LocalDateTime timestamp;
    private String model;
    private GradingMetadata metadata;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CriteriaEvaluation {
        private String criteria;
        private List<FileAnalysis> fileAnalyses;
        private Integer rating;
        private String summary;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileAnalysis {
        private String fileName;
        private String comment;
        private String criteriaEvaluation;
        private Integer rating;
        private List<String> suggestions;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FolderStructureEvaluation {
        private String analysis;
        private String suggestions;
        private Integer rating;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradingMetadata {
        private Integer totalFiles;
        private Integer totalCriteria;
        private Integer processingTimeMs;
        private String gradingEngine;
        private Boolean hadStreaming;
    }
}
