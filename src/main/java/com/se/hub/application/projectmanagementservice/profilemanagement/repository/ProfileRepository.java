package com.se.hub.application.projectmanagementservice.profilemanagement.repository;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, String> {
    Optional<Profile> findByUserId(String userId);
    boolean existsByUserId(String userId);

    /**
     * Find all profiles with all relationships loaded in a single query to avoid N+1 problem.
     * Uses LEFT JOIN FETCH to eagerly load:
     * - user and user.role
     * - userStats
     * - level
     * - achievements
     */
    @Query("""
        SELECT DISTINCT p FROM Profile p
        LEFT JOIN FETCH p.user u
        LEFT JOIN FETCH u.role
        LEFT JOIN FETCH p.userStats
        LEFT JOIN FETCH p.level
        LEFT JOIN FETCH p.achievements
        """)
    Page<Profile> findAllWithRelations(Pageable pageable);

    /**
     * Find profile by userId with all relationships loaded.
     */
    @EntityGraph(attributePaths = {"user", "user.role", "userStats", "level", "achievements"})
    @Query("SELECT p FROM Profile p WHERE p.user.id = :userId")
    Optional<Profile> findByUserIdWithRelations(@Param("userId") String userId);

    /**
     * Find profile by profileId with all relationships loaded.
     */
    @EntityGraph(attributePaths = {"user", "user.role", "userStats", "level", "achievements"})
    @Query("SELECT p FROM Profile p WHERE p.id = :profileId")
    Optional<Profile> findByIdWithRelations(@Param("profileId") String profileId);
}
