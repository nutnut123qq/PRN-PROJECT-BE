package com.se.hub.application.projectmanagementservice.administration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamStatsResponse {
    private Long totalExams;
    private Long totalFinalExams;
    private Long totalPracticalExams;
    private Long examsCreatedLast7Days;
    private Long examsCreatedThisMonth;
    private List<AdminExamResponse> recentExams;
}
