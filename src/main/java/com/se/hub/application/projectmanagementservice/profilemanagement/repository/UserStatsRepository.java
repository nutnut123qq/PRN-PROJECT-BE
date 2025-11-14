package com.se.hub.application.projectmanagementservice.profilemanagement.repository;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface UserStatsRepository extends JpaRepository<UserStats, String> {
    Optional<UserStats> findByProfileId(String profileId);

    @Modifying
    @Query("""
        UPDATE UserStats us
        SET us.points = us.points + :points,
            us.examsDone = us.examsDone + :examsDone,
            us.cmtCount = us.cmtCount + :cmtCount,
            us.docsUploaded = us.docsUploaded + :docsUploaded,
            us.postsUploaded = us.postsUploaded + :postsUploaded,
            us.postShared = us.postShared + :postShared,
            us.updatedDate = CURRENT_TIMESTAMP
        WHERE us.profile.user.id = :userId
        """)
    void updateUserStats(@Param("userId") String userId,
                        @Param("points") int points,
                        @Param("examsDone") int examsDone,
                        @Param("cmtCount") int cmtCount,
                        @Param("docsUploaded") int docsUploaded,
                        @Param("postsUploaded") int postsUploaded,
                        @Param("postShared") int postShared);

    /**
     * Atomically increment points for a user.
     * Uses native UPDATE query to avoid race conditions.
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_stats us
        SET points = points + :pointsToAdd,
            updated_date = CURRENT_TIMESTAMP
        WHERE us.profile_id IN (
            SELECT p.id FROM profile p WHERE p.user_id = :userId
        )
        """, nativeQuery = true)
    void incrementPoints(@Param("userId") String userId, @Param("pointsToAdd") int pointsToAdd);

    /**
     * Atomically increment examsDone for a user.
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_stats us
        SET exams_done = exams_done + 1,
            updated_date = CURRENT_TIMESTAMP
        WHERE us.profile_id IN (
            SELECT p.id FROM profile p WHERE p.user_id = :userId
        )
        """, nativeQuery = true)
    void incrementExamsDone(@Param("userId") String userId);

    /**
     * Atomically increment comment count for a user.
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_stats us
        SET cmt_count = cmt_count + 1,
            updated_date = CURRENT_TIMESTAMP
        WHERE us.profile_id IN (
            SELECT p.id FROM profile p WHERE p.user_id = :userId
        )
        """, nativeQuery = true)
    void incrementCommentCount(@Param("userId") String userId);

    /**
     * Atomically increment posts uploaded for a user.
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_stats us
        SET posts_uploaded = posts_uploaded + 1,
            updated_date = CURRENT_TIMESTAMP
        WHERE us.profile_id IN (
            SELECT p.id FROM profile p WHERE p.user_id = :userId
        )
        """, nativeQuery = true)
    void incrementPostsUploaded(@Param("userId") String userId);

    /**
     * Atomically increment docs uploaded for a user.
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_stats us
        SET docs_uploaded = docs_uploaded + 1,
            updated_date = CURRENT_TIMESTAMP
        WHERE us.profile_id IN (
            SELECT p.id FROM profile p WHERE p.user_id = :userId
        )
        """, nativeQuery = true)
    void incrementDocsUploaded(@Param("userId") String userId);

    /**
     * Atomically increment post shared for a user.
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_stats us
        SET post_shared = post_shared + 1,
            updated_date = CURRENT_TIMESTAMP
        WHERE us.profile_id IN (
            SELECT p.id FROM profile p WHERE p.user_id = :userId
        )
        """, nativeQuery = true)
    void incrementPostShared(@Param("userId") String userId);

    /**
     * Atomically increment both points and examsDone for a user.
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_stats us
        SET points = points + :pointsToAdd,
            exams_done = exams_done + 1,
            updated_date = CURRENT_TIMESTAMP
        WHERE us.profile_id IN (
            SELECT p.id FROM profile p WHERE p.user_id = :userId
        )
        """, nativeQuery = true)
    void incrementExamStats(@Param("userId") String userId, @Param("pointsToAdd") int pointsToAdd);
}
