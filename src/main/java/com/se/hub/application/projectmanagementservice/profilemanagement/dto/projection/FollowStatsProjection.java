package com.se.hub.application.projectmanagementservice.profilemanagement.dto.projection;

/**
 * Projection interface for follow statistics query results.
 * Used to retrieve followerCount, followingCount, and isFollowing in a single query.
 */
public interface FollowStatsProjection {
    long getFollowerCount();
    long getFollowingCount();
    boolean getIsFollowing();
}

