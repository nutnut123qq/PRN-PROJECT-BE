package com.se.hub.application.projectmanagementservice.interactionmanagement.repository;

import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Reaction;
import com.se.hub.application.projectmanagementservice.interactionmanagement.enumration.ReactionType;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReactionRepository extends JpaRepository<Reaction, String> {
    
    /**
     * Find reaction by target and user
     */
    Optional<Reaction> findByTargetTypeAndTargetIdAndUser(String targetType, String targetId, User user);
    
    /**
     * Count reactions by target and reaction type
     */
    long countByTargetTypeAndTargetIdAndReactionType(String targetType, String targetId, ReactionType reactionType);
    
    /**
     * Delete reaction by target and user
     */
    void deleteByTargetTypeAndTargetIdAndUser(String targetType, String targetId, User user);
    
    /**
     * Check if reaction exists
     */
    boolean existsByTargetTypeAndTargetIdAndUser(String targetType, String targetId, User user);
}
