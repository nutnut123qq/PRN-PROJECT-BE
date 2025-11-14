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
public class DashboardStatsResponse {
    
    // Overview statistics
    private OverviewStats overview;
    
    // Charts data
    private List<ChartDataPoint> usersGrowth;
    private List<ChartDataPoint> blogsPerDay;
    
    // Recent activities
    private List<AdminUserResponse> recentUsers;
    private List<AdminBlogResponse> recentBlogs;
    private List<AdminCommentResponse> recentComments;
    private List<AdminReportResponse> pendingReportsDetail;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverviewStats {
        private Long totalUsers;
        private Long totalBlogs;
        private Long totalComments;
        private Long activeUsersToday;
        private Long pendingReports;
        private Long blogsToday;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartDataPoint {
        private String date;
        private Long count;
    }
}
