package com.se.hub.application.projectmanagementservice.codegrader.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodeGradingRequest {
    
    @NotBlank(message = "Repository session ID không được để trống")
    private String sessionId;
    
    @NotEmpty(message = "Danh sách files không được để trống")
    private List<String> selectedFiles;
    
    @NotEmpty(message = "Danh sách tiêu chí không được để trống")
    private List<String> criteriasList;
    
    @Size(max = 1000, message = "Mô tả project không được vượt quá 1000 ký tự")
    private String projectDescription;
    
    @Size(max = 500, message = "Tiêu chí cấu trúc thư mục không được vượt quá 500 ký tự")
    private String folderStructureCriteria;
    
    @Builder.Default
    private List<String> extensions = null;
    
    @Builder.Default
    private Boolean includeStreaming = false;
    
    @Size(max = 2000, message = "Câu hỏi/đề bài không được vượt quá 2000 ký tự")
    private String question;
    
    @Size(max = 1000, message = "Output mong đợi không được vượt quá 1000 ký tự")
    private String expectedOutput;
    
    @Builder.Default
    private Boolean checkLogic = true;
    
    @Builder.Default
    private Boolean checkPerformance = false;
    
    @Builder.Default
    private Boolean checkEdgeCases = true;

    @NotBlank(message = "Exercise ID không được để trống")
    private String exerciseId;

    private String userId;
}
