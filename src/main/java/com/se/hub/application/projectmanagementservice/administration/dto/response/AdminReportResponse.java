package com.se.hub.application.projectmanagementservice.administration.dto.response;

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
public class AdminReportResponse {
    private String id;
    private String targetType;
    private String targetId;
    private String status;
    private String reporterId;
    private String reporterUsername;
    private List<String> reasons;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
