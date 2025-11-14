package com.se.hub.application.projectmanagementservice.profilemanagement.repository;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Achievement;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, String> {
    boolean existsByAchievementType(String achievementType);
    
    @Cacheable(value = "achievements", key = "#achievementType")
    Optional<Achievement> findByAchievementType(String achievementType);
    
    /**
     * Find earned achievements by filtering at database level based on UserStats criteria.
     * This avoids loading all achievements and filtering in memory.
     * 
     * @param points User's points
     * @param examsDone User's exams done count
     * @param cmtCount User's comment count
     * @param docsUploaded User's docs uploaded count
     * @param postsUploaded User's posts uploaded count
     * @param postShared User's posts shared count
     * @return List of achievements that match the criteria
     */
    @Query("""
        SELECT a FROM Achievement a
        WHERE a.minPoints <= :points
        AND a.minExamsDone <= :examsDone
        AND a.minCmtCount <= :cmtCount
        AND a.minDocsUploaded <= :docsUploaded
        AND a.minPostsUploaded <= :postsUploaded
        AND a.minPostShared <= :postShared
        """)
    List<Achievement> findEarnedAchievements(
        @Param("points") int points,
        @Param("examsDone") int examsDone,
        @Param("cmtCount") int cmtCount,
        @Param("docsUploaded") int docsUploaded,
        @Param("postsUploaded") int postsUploaded,
        @Param("postShared") int postShared
    );
}
