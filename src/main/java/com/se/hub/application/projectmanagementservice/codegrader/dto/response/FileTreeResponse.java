package com.se.hub.application.projectmanagementservice.codegrader.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTreeResponse {
    
    private String sessionId;
    private String repositoryUrl;
    private List<FileTreeNode> fileTree;
    private Integer totalFiles;
    private List<String> supportedExtensions;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileTreeNode {
        private String label;
        private String value;
        private Boolean isFile;
        private String extension;
    }
}
