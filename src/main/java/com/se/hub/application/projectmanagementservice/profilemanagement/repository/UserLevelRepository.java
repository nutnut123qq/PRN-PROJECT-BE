package com.se.hub.application.projectmanagementservice.profilemanagement.repository;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserLevel;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserLevelRepository extends JpaRepository<UserLevel,String> {
    
    @Cacheable(value = "userLevels", key = "#level")
    Optional<UserLevel> findByLevel(String level);
    
    boolean existsByLevel(String level);

    /**
     * find user level by points: min < points < max
     *
     * @author catsocute
     * @param points int
     * @return UserLevel
     */
    @Cacheable(value = "userLevels", key = "'points_' + #points")
    @Query("SELECT ul FROM UserLevel ul WHERE :points >= ul.minPoints AND :points < ul.maxPoints")
    Optional<UserLevel> findLevelByPoints(@Param("points") int points);
}
