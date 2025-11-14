package com.se.hub.application.projectmanagementservice.administration.service;

import com.se.hub.application.projectmanagementservice.administration.dto.response.DashboardStatsResponse;

public interface AdminDashboardService {
    
    /**
     * Get dashboard statistics
     *
     * @return Dashboard statistics with overview, charts, and recent activities
     */
    DashboardStatsResponse getDashboardStats();
}
