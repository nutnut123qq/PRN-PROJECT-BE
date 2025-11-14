package com.se.hub.application.projectmanagementservice.administration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatsResponse {
    private Long totalUsers;
    private Long activeUsers;
    private Long bannedUsers;
    private Long newUsersLast7Days;
    private Long adminCount;
    private Long staffCount;
    private Long userCount;
}
