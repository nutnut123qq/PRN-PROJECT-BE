package com.se.hub.application.projectmanagementservice.profilemanagement.mapper;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserStats;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.UserStatsResponse;
import org.mapstruct.Mapper;

/**
 * UserStats mapper interface
 * Maps UserStats entity to UserStatsResponse DTO
 */
@Mapper(componentModel = "spring")
public interface UserStatsMapper {
    UserStatsResponse toUserStatsResponse(UserStats userStats);
    UserStats fromUserStatsResponse(UserStatsResponse userStatsResponse);
}
