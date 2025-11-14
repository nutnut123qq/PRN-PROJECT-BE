package com.se.hub.application.projectmanagementservice.profilemanagement.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserLevel;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.UserLevelResponse;

public interface UserLevelService {
    /**
     * Create user level when create default profile
     *
     * @author catsocute
     * @since 9/16/2025
     */
    UserLevel createUserLevel(CreateUserLevelRequest request);

    /**
     * Get user level by points
     *
     * @author catsocute
     * @since 9/16/2025
     */
    UserLevel getUserLevelByPoints(int points);

    /**
     * Update user level by id
     *
     * @author catsocute
     * @param id String
     * @param request UpdateUserLevelRequest
     * @since 9/16/2025
     */
    UserLevelResponse updateById(String id, UpdateUserLevelRequest request);

    /**
     * Delete user level by id
     *
     * @author catsocute
     * @param id String
     * @since 9/16/2025
     */
    void deleteById(String id);

    /**
     * Get all user levels with pagination
     * @author catsocute
     * @param pagingRequest PagingRequest
     * @since 9/16/2025
     */
    PagingResponse<UserLevelResponse> getAllUserLevels(PagingRequest pagingRequest);

    /**
     * Get user level by ID
     * @author catsocute
     * @param id String
     * @since 9/16/2025
     */
    UserLevelResponse getUserLevelById(String id);

}
