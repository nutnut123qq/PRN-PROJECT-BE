package com.se.hub.application.projectmanagementservice.administration.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.administration.constant.AdminConstant;
import com.se.hub.application.projectmanagementservice.administration.dto.response.DashboardStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping("/stats")
    public ResponseEntity<GenericResponse<DashboardStatsResponse>> getDashboardStats() {

        DashboardStatsResponse data = adminDashboardService.getDashboardStats();

        GenericResponse<DashboardStatsResponse> genericResponse = GenericResponse.<DashboardStatsResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.DASHBOARD_STATS_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.DASHBOARD_STATS_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }
}
