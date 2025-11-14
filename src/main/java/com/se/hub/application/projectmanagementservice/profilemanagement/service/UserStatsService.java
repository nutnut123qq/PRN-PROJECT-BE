package com.se.hub.application.projectmanagementservice.profilemanagement.service;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserStats;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateUserStatsRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ContributionActivityResponse;


public interface UserStatsService {
    /**
     * Create user stats when create default profile
     * @author catsocute
     *
     */
    UserStats createUserStats(CreateUserStatsRequest request);

    /**
     * get user stats by profileId
     * @author catsocute
     * @param profileId String
     */
    UserStats getUserStatsByProfileId(String profileId);

    /**
     * Create user stats when create default profile
     * @author catsocute
     * @param id String
     */
    UserStats getUserStatsById(String id);

    /**
     * Create user stats when create default profile
     * @author catsocute
     * @param profileId String
     */
    UserStats resetUserStatsByProfileId(String profileId);

    /**
     * Increment points and examsDone when completing an exam
     * @param userId User ID
     * @param pointsToAdd Points to add
     */
    UserStats incrementExamStats(String userId, int pointsToAdd);

    /**
     * Increment cmtCount when user comments
     * @param userId User ID
     */
    UserStats incrementCommentCount(String userId);

    /**
     * Increment postsUploaded when admin approves a post
     * @param userId User ID
     */
    UserStats incrementPostsUploaded(String userId);

    /**
     * Increment points by a specific amount
     * @param userId User ID
     * @param pointsToAdd Points to add
     */
    UserStats incrementPoints(String userId, int pointsToAdd);

    /**
     * Decrement points by a specific amount
     * @param userId User ID
     * @param pointsToSubtract Points to subtract
     */
    UserStats decrementPoints(String userId, int pointsToSubtract);

    /**
     * Decrement postsUploaded when admin unapproves a post
     * @param userId User ID
     */
    UserStats decrementPostsUploaded(String userId);

    /**
     * Increment only examsDone without adding points
     * @param userId User ID
     */
    UserStats incrementExamsDoneOnly(String userId);

    /**
     * Get contribution activities grouped by day for a user
     * Only counts approved blogs (isApproved = true)
     * @param userId User ID
     * @param year Year to get activities
     * @return ContributionActivityResponse with activities grouped by month and week
     */
    ContributionActivityResponse getContributionActivities(String userId, int year);

}
