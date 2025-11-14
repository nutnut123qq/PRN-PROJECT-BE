package com.se.hub.application.projectmanagementservice.profilemanagement.repository;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Follow;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.projection.FollowStatsProjection;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, String> {
    
    // Kiểm tra xem user A có follow user B không
    boolean existsByFollowerAndFollowing(User follower, User following);
    
    // Tìm follow relationship
    Optional<Follow> findByFollowerAndFollowing(User follower, User following);
    
    // Đếm số followers của một user
    long countByFollowing(User following);
    
    // Đếm số following của một user
    long countByFollower(User follower);
    
    // Lấy danh sách followers của một user (N+1 query - deprecated, use findFollowersByUserWithProfile instead)
    @Query("SELECT f.follower FROM Follow f WHERE f.following = :user")
    List<User> findFollowersByUser(@Param("user") User user);
    
    // Lấy danh sách following của một user (N+1 query - deprecated, use findFollowingByUserWithProfile instead)
    @Query("SELECT f.following FROM Follow f WHERE f.follower = :user")
    List<User> findFollowingByUser(@Param("user") User user);
    
    /**
     * Find followers with profile and all relationships loaded in a single query.
     * Uses LEFT JOIN FETCH to eagerly load:
     * - follower.profile
     * - follower.profile.user and user.role
     * - follower.profile.userStats
     * - follower.profile.level
     * - follower.profile.achievements
     */
    @Query("""
        SELECT DISTINCT f.follower.profile FROM Follow f
        LEFT JOIN FETCH f.follower.profile.user u
        LEFT JOIN FETCH u.role
        LEFT JOIN FETCH f.follower.profile.userStats
        LEFT JOIN FETCH f.follower.profile.level
        LEFT JOIN FETCH f.follower.profile.achievements
        WHERE f.following = :user
        """)
    List<Profile> findFollowersByUserWithProfile(@Param("user") User user);
    
    /**
     * Find following with profile and all relationships loaded in a single query.
     * Uses LEFT JOIN FETCH to eagerly load:
     * - following.profile
     * - following.profile.user and user.role
     * - following.profile.userStats
     * - following.profile.level
     * - following.profile.achievements
     */
    @Query("""
        SELECT DISTINCT f.following.profile FROM Follow f
        LEFT JOIN FETCH f.following.profile.user u
        LEFT JOIN FETCH u.role
        LEFT JOIN FETCH f.following.profile.userStats
        LEFT JOIN FETCH f.following.profile.level
        LEFT JOIN FETCH f.following.profile.achievements
        WHERE f.follower = :user
        """)
    List<Profile> findFollowingByUserWithProfile(@Param("user") User user);
    
    /**
     * Count followers for a user (for pagination)
     */
    @Query("SELECT COUNT(f) FROM Follow f WHERE f.following = :user")
    long countFollowersByUser(@Param("user") User user);
    
    /**
     * Count following for a user (for pagination)
     */
    @Query("SELECT COUNT(f) FROM Follow f WHERE f.follower = :user")
    long countFollowingByUser(@Param("user") User user);
    
    /**
     * Get follow statistics in a single query.
     * Returns followerCount, followingCount, and isFollowing status.
     */
    @Query(value = """
        SELECT 
            (SELECT COUNT(*) FROM follow f1 WHERE f1.following_id = :userId) as followerCount,
            (SELECT COUNT(*) FROM follow f2 WHERE f2.follower_id = :userId) as followingCount,
            CASE WHEN EXISTS (
                SELECT 1 FROM follow f3 
                WHERE f3.follower_id = :currentUserId 
                AND f3.following_id = :userId
            ) THEN true ELSE false END as isFollowing
        """, nativeQuery = true)
    FollowStatsProjection getFollowStats(@Param("userId") String userId, 
                                         @Param("currentUserId") String currentUserId);
}
