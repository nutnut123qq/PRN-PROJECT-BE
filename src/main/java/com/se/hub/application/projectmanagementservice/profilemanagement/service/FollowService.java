package com.se.hub.application.projectmanagementservice.profilemanagement.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FollowStatsResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ProfileResponse;

import java.util.List;

public interface FollowService {
    
    /**
     * Follow một user
     * @param targetUserId ID của user muốn follow
     */
    void followUser(String targetUserId);
    
    /**
     * Unfollow một user
     * @param targetUserId ID của user muốn unfollow
     */
    void unfollowUser(String targetUserId);
    
    /**
     * Lấy danh sách followers của một user
     * @param userId ID của user
     * @return Danh sách profile của followers
     * @deprecated Use getFollowers(String userId, PagingRequest pagingRequest) instead
     */
    @Deprecated
    List<ProfileResponse> getFollowers(String userId);
    
    /**
     * Lấy danh sách followers của một user với pagination
     * @param userId ID của user
     * @param pagingRequest Paging request
     * @return Paged response với danh sách profile của followers
     */
    PagingResponse<ProfileResponse> getFollowers(String userId, PagingRequest pagingRequest);
    
    /**
     * Lấy danh sách following của một user
     * @param userId ID của user
     * @return Danh sách profile của following
     * @deprecated Use getFollowing(String userId, PagingRequest pagingRequest) instead
     */
    @Deprecated
    List<ProfileResponse> getFollowing(String userId);
    
    /**
     * Lấy danh sách following của một user với pagination
     * @param userId ID của user
     * @param pagingRequest Paging request
     * @return Paged response với danh sách profile của following
     */
    PagingResponse<ProfileResponse> getFollowing(String userId, PagingRequest pagingRequest);
    
    /**
     * Lấy thống kê follow (số followers và following)
     * @param userId ID của user
     * @return Thống kê follow
     */
    FollowStatsResponse getFollowStats(String userId);
    
    /**
     * Kiểm tra xem current user có follow target user không
     * @param targetUserId ID của user cần kiểm tra
     * @return true nếu đang follow, false nếu không
     */
    boolean isFollowing(String targetUserId);
}
