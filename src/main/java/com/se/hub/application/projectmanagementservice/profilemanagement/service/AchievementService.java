package com.se.hub.application.projectmanagementservice.profilemanagement.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Achievement;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserStats;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.AchievementResponse;

import java.util.List;


public interface AchievementService {
    /**
     * Create achievement
     *
     * @author catsocute
     * @param request CreateAchievementRequest
     */
    AchievementResponse createAchievement(CreateAchievementRequest request);

    /**
     * Get achievements by user stats
     *
     * @author catsocute
     * @param userStats CreateAchievementRequest
     */
    List<Achievement> getAchievementsByUserStats(UserStats userStats);

    /**
     * Update achievement by id
     *
     * @author catsocute
     * @param achievementId String
     * @param request UpdateAchievementRequest
     */
    AchievementResponse updateById(String achievementId, UpdateAchievementRequest request);

    /**
     * Update achievement by achievement type
     *
     * @author catsocute
     * @param achievementType String
     * @param request UpdateAchievementRequest
     */
    AchievementResponse updateByAchievementType(String achievementType, UpdateAchievementRequest request);

    /**
     * Delete achievement by id
     *
     * @author catsocute
     * @param achievementId String
     */
    void deleteById(String achievementId);

    /**
     * Update achievement by id
     *
     * @author catsocute
     * @param achievementType String
     */
    void deleteByAchievementType(String achievementType);

    /**
     * Get all achievements with pagination
     * @author catsocute
     * @param pagingRequest PagingRequest
     * @since 9/16/2025
     */
    PagingResponse<AchievementResponse> getAllAchievements(PagingRequest pagingRequest);

    /**
     * Get achievement by ID
     * @author catsocute
     * @param id String
     * @since 9/16/2025
     */
    AchievementResponse getAchievementById(String id);
}
