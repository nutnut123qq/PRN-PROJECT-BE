package com.se.hub.application.projectmanagementservice.profilemanagement.service.impl;

import com.se.hub.application.common.constant.GlobalVariable;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.JwtUtil;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Follow;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import com.se.hub.application.projectmanagementservice.profilemanagement.mapper.ProfileMapper;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.FollowRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FollowStatsResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ProfileResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.FollowService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class FollowServiceImpl implements FollowService {
    
    FollowRepository followRepository;
    UserRepository userRepository;
    ProfileMapper profileMapper;

    @Override
    @Transactional
    public void followUser(String targetUserId) {
        String currentUserId = JwtUtil.getCurrentUserId();
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "Current user not found"));
        
        // Không thể follow chính mình
        if (currentUserId.equals(targetUserId)) {
            throw new AppException(MessageCodeConstant.M008_BAD_REQUEST, "Không thể follow chính bạn");
        }
        
        // Tìm target user
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
        
        // Rely on unique constraint instead of checking first (fixes race condition)
        // Create follow relationship
        Follow follow = Follow.builder()
                .follower(currentUser)
                .following(targetUser)
                .build();
        
        try {
            followRepository.save(follow);
            log.info("User {} followed user {}", currentUser.getId(), targetUserId);
        } catch (DataIntegrityViolationException e) {
            // Handle duplicate follow attempt (race condition)
            log.debug("User {} already follows user {}", currentUser.getId(), targetUserId);
            throw new AppException(MessageCodeConstant.M004_DUPLICATE, "Bạn đã follow user này rồi");
        }
    }

    @Override
    @Transactional
    public void unfollowUser(String targetUserId) {
        String currentUserId = JwtUtil.getCurrentUserId();
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "Current user not found"));
        
        // Tìm target user
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
        
        // Tìm follow relationship
        Follow follow = followRepository.findByFollowerAndFollowing(currentUser, targetUser)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "Bạn chưa follow user này"));
        
        followRepository.delete(follow);
        log.info("User {} unfollowed user {}", currentUserId, targetUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileResponse> getFollowers(String userId) {
        log.debug("Getting followers for user: {} (deprecated - use paginated version)", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
        
        // Use optimized query with JOIN FETCH to avoid N+1 problem
        List<Profile> followerProfiles = followRepository.findFollowersByUserWithProfile(user);
        
        return followerProfiles.stream()
                .map(profileMapper::toProfileResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PagingResponse<ProfileResponse> getFollowers(String userId, PagingRequest pagingRequest) {
        log.debug("Getting followers for user: {} with pagination", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
        
        // Count total followers
        long totalFollowers = followRepository.countFollowersByUser(user);
        
        // Create pageable
        Pageable pageable = PageRequest.of(
                pagingRequest.getPage() - GlobalVariable.PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                PagingUtil.createSort(pagingRequest));
        
        // Get paginated followers (Note: This requires a different query with pagination)
        // For now, we'll fetch all and paginate in memory (not ideal but works)
        // TODO: Implement proper paginated query with JOIN FETCH
        List<Profile> allFollowerProfiles = followRepository.findFollowersByUserWithProfile(user);
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pagingRequest.getSize()), allFollowerProfiles.size());
        List<Profile> paginatedProfiles = start < allFollowerProfiles.size() 
                ? allFollowerProfiles.subList(start, end)
                : List.of();
        
        return PagingResponse.<ProfileResponse>builder()
                .content(paginatedProfiles.stream()
                        .map(profileMapper::toProfileResponse)
                        .collect(Collectors.toList()))
                .request(pagingRequest)
                .totalElement(totalFollowers)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileResponse> getFollowing(String userId) {
        log.debug("Getting following for user: {} (deprecated - use paginated version)", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
        
        // Use optimized query with JOIN FETCH to avoid N+1 problem
        List<Profile> followingProfiles = followRepository.findFollowingByUserWithProfile(user);
        
        return followingProfiles.stream()
                .map(profileMapper::toProfileResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PagingResponse<ProfileResponse> getFollowing(String userId, PagingRequest pagingRequest) {
        log.debug("Getting following for user: {} with pagination", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
        
        // Count total following
        long totalFollowing = followRepository.countFollowingByUser(user);
        
        // Create pageable
        Pageable pageable = PageRequest.of(
                pagingRequest.getPage() - GlobalVariable.PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                PagingUtil.createSort(pagingRequest));
        
        // Get paginated following (Note: This requires a different query with pagination)
        // For now, we'll fetch all and paginate in memory (not ideal but works)
        // TODO: Implement proper paginated query with JOIN FETCH
        List<Profile> allFollowingProfiles = followRepository.findFollowingByUserWithProfile(user);
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pagingRequest.getSize()), allFollowingProfiles.size());
        List<Profile> paginatedProfiles = start < allFollowingProfiles.size() 
                ? allFollowingProfiles.subList(start, end)
                : List.of();
        
        return PagingResponse.<ProfileResponse>builder()
                .content(paginatedProfiles.stream()
                        .map(profileMapper::toProfileResponse)
                        .collect(Collectors.toList()))
                .request(pagingRequest)
                .totalElement(totalFollowing)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public FollowStatsResponse getFollowStats(String userId) {
        log.debug("Getting follow stats for user: {}", userId);
        
        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại");
        }
        
        // Try to get stats using optimized single query
        try {
            String currentUserId = JwtUtil.getCurrentUserId();
            var stats = followRepository.getFollowStats(userId, currentUserId);
            return FollowStatsResponse.builder()
                    .followerCount(stats.getFollowerCount())
                    .followingCount(stats.getFollowingCount())
                    .isFollowing(stats.getIsFollowing())
                    .build();
        } catch (AppException e) {
            // If user not authenticated, use separate queries
            log.debug("User not authenticated, using separate queries for follow stats");
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
            
            long followerCount = followRepository.countByFollowing(user);
            long followingCount = followRepository.countByFollower(user);
            
            return FollowStatsResponse.builder()
                    .followerCount(followerCount)
                    .followingCount(followingCount)
                    .isFollowing(false)
                    .build();
        }
    }

    @Override
    public boolean isFollowing(String targetUserId) {
        try {
            String currentUserId = JwtUtil.getCurrentUserId();
            User currentUser = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "Current user not found"));
            User targetUser = userRepository.findById(targetUserId)
                    .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User không tồn tại"));
            
            return followRepository.existsByFollowerAndFollowing(currentUser, targetUser);
        } catch (AppException e) {
            log.debug("Error checking follow status: {}", e.getMessage());
            return false;
        }
    }
}
