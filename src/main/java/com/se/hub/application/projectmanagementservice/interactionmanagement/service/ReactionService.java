package com.se.hub.application.projectmanagementservice.interactionmanagement.service;

import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response.ReactionToggleResult;
import com.se.hub.application.projectmanagementservice.interactionmanagement.enumration.ReactionType;

public interface ReactionService {
    
    /**
     * Toggle reaction (like/unlike) for a target (comment, blog, etc.)
     * Returns true if reaction was added, false if removed
     * @deprecated Use {@link #toggleReactionWithCount(String, String, ReactionType)} instead
     */
    @Deprecated
    boolean toggleReaction(String targetType, String targetId, ReactionType reactionType);
    
    /**
     * Toggle reaction (like/unlike) for a target and return both toggle result and count.
     * This is more efficient as it returns the count in the same operation.
     * @param targetType The target type (BLOG, COMMENT, etc.)
     * @param targetId The target ID
     * @param reactionType The reaction type (LIKE, etc.)
     * @return ReactionToggleResult containing isAdded flag and current count
     */
    ReactionToggleResult toggleReactionWithCount(String targetType, String targetId, ReactionType reactionType);
    
    /**
     * Get reaction count for a target
     */
    long getReactionCount(String targetType, String targetId, ReactionType reactionType);
    
    /**
     * Check if current user has reacted to target
     */
    boolean hasUserReacted(String targetType, String targetId);
}
