package com.se.hub.application.projectmanagementservice.administration.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class DocumentStatsResponse {
    private long totalDocuments;
    private long documentsCreatedLast7Days;
    private long documentsCreatedThisMonth;
    private List<AdminDocumentResponse> recentDocuments;
}
