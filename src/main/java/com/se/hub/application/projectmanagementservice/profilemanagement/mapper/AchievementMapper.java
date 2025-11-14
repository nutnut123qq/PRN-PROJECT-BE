package com.se.hub.application.projectmanagementservice.profilemanagement.mapper;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Achievement;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.AchievementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

/**
 * Achievement mapper interface
 * Maps Achievement entity to AchievementResponse DTO
 */
@Mapper(componentModel = "spring")
public interface AchievementMapper {
    AchievementResponse toAchievementResponse(Achievement achievement);
    Achievement toAchievement(CreateAchievementRequest request);
    void updateAchievementFromRequest(UpdateAchievementRequest request, @MappingTarget Achievement achievement);
}
