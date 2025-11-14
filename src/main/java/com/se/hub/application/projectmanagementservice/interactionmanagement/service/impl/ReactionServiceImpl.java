package com.se.hub.application.projectmanagementservice.interactionmanagement.service.impl;

import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response.ReactionToggleResult;
import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Comment;
import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Reaction;
import com.se.hub.application.projectmanagementservice.interactionmanagement.enumration.ReactionType;
import com.se.hub.application.projectmanagementservice.interactionmanagement.enumration.TargetType;
import com.se.hub.application.projectmanagementservice.interactionmanagement.repository.CommentRepository;
import com.se.hub.application.projectmanagementservice.interactionmanagement.repository.ReactionRepository;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.ReactionService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserUtilService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReactionServiceImpl implements ReactionService {
    
    private final ReactionRepository reactionRepository;
    private final CommentRepository commentRepository;
    private final UserUtilService userUtilService;
    private final UserStatsService userStatsService;
    
    /**
     * Toggle reaction (like/unlike) for a target.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * Race conditions are handled using unique constraint with exception handling.
     * 
     * Note: We use synchronous code within transaction - virtual threads handle
     * concurrency automatically without needing async/await patterns.
     */
    @Override
    @Transactional
    public boolean toggleReaction(String targetType, String targetId, ReactionType reactionType) {
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        
        log.info("Toggle reaction for target: {} {}, reaction type: {}, user: {}", 
                targetType, targetId, reactionType, currentUser.getId());
        
        // Blocking I/O - virtual thread yields here
        Optional<Reaction> existingReaction = reactionRepository
                .findByTargetTypeAndTargetIdAndUser(targetType, targetId, currentUser);
        
        boolean isAdded = false;
        
        if (existingReaction.isPresent()) {
            Reaction reaction = existingReaction.get();
            
            if (reaction.getReactionType() == reactionType) {
                // Same reaction type, remove it (unlike)
                log.info("Removing reaction");
                
                // Nếu là LIKE reaction cho COMMENT thì trừ point của comment owner
                if (reactionType == ReactionType.LIKE && TargetType.COMMENT.name().equals(targetType)) {
                    updateCommentOwnerPoints(targetId, -1);
                }
                
                // Blocking I/O - virtual thread yields here
                reactionRepository.delete(reaction);
                isAdded = false;
            } else {
                // Different reaction type, update it
                log.info("Updating reaction from {} to {}", reaction.getReactionType(), reactionType);
                
                // Xử lý points khi thay đổi reaction type cho COMMENT
                // Blocking I/O - virtual thread yields here
                if (TargetType.COMMENT.name().equals(targetType)) {
                    if (reaction.getReactionType() == ReactionType.LIKE && reactionType != ReactionType.LIKE) {
                        // Từ LIKE sang khác: trừ 1 point
                        updateCommentOwnerPoints(targetId, -1);
                    } else if (reaction.getReactionType() != ReactionType.LIKE && reactionType == ReactionType.LIKE) {
                        // Từ khác sang LIKE: cộng 1 point
                        updateCommentOwnerPoints(targetId, 1);
                    }
                }
                
                reaction.setReactionType(reactionType);
                // Blocking I/O - virtual thread yields here
                reactionRepository.save(reaction);
                isAdded = true;
            }
        } else {
            // New reaction - use unique constraint to handle race conditions
            log.info("Creating new reaction");
            
            Reaction newReaction = Reaction.builder()
                    .targetType(targetType)
                    .targetId(targetId)
                    .user(currentUser)
                    .reactionType(reactionType)
                    .build();
            
            try {
                // Blocking I/O - virtual thread yields here
                reactionRepository.save(newReaction);
                
                // Nếu là LIKE reaction cho COMMENT thì cộng point cho comment owner
                // Blocking I/O - virtual thread yields here
                if (reactionType == ReactionType.LIKE && TargetType.COMMENT.name().equals(targetType)) {
                    updateCommentOwnerPoints(targetId, 1);
                }
                
                isAdded = true;
            } catch (DataIntegrityViolationException e) {
                // Race condition: another thread already created the reaction
                // Fetch the existing reaction and handle it
                log.warn("Race condition detected: reaction already exists, fetching existing reaction");
                // Blocking I/O - virtual thread yields here
                Optional<Reaction> existingReactionAfterRace = reactionRepository
                        .findByTargetTypeAndTargetIdAndUser(targetType, targetId, currentUser);
                
                if (existingReactionAfterRace.isPresent()) {
                    Reaction reaction = existingReactionAfterRace.get();
                    
                    if (reaction.getReactionType() == reactionType) {
                        // Same reaction type, remove it (unlike)
                        log.info("Removing reaction after race condition");
                        
                        if (reactionType == ReactionType.LIKE && TargetType.COMMENT.name().equals(targetType)) {
                            updateCommentOwnerPoints(targetId, -1);
                        }
                        
                        // Blocking I/O - virtual thread yields here
                        reactionRepository.delete(reaction);
                        isAdded = false;
                    } else {
                        // Different reaction type, update it
                        log.info("Updating reaction from {} to {} after race condition", 
                                reaction.getReactionType(), reactionType);
                        
                        // Xử lý points khi thay đổi reaction type cho COMMENT
                        // Blocking I/O - virtual thread yields here
                        if (TargetType.COMMENT.name().equals(targetType)) {
                            if (reaction.getReactionType() == ReactionType.LIKE && reactionType != ReactionType.LIKE) {
                                // Từ LIKE sang khác: trừ 1 point
                                updateCommentOwnerPoints(targetId, -1);
                            } else if (reaction.getReactionType() != ReactionType.LIKE && reactionType == ReactionType.LIKE) {
                                // Từ khác sang LIKE: cộng 1 point
                                updateCommentOwnerPoints(targetId, 1);
                            }
                        }
                        
                        reaction.setReactionType(reactionType);
                        // Blocking I/O - virtual thread yields here
                        reactionRepository.save(reaction);
                        isAdded = true;
                    }
                } else {
                    // Should not happen, but handle gracefully
                    log.error("DataIntegrityViolationException but reaction not found after retry");
                    throw new RuntimeException("Failed to toggle reaction due to race condition", e);
                }
            }
        }
        
        return isAdded;
    }
    
    /**
     * Toggle reaction and return both toggle result and count.
     * 
     * Virtual Thread Best Practice: Uses synchronous blocking I/O operations.
     * Virtual threads yield during database queries, enabling high concurrency.
     */
    @Override
    public ReactionToggleResult toggleReactionWithCount(String targetType, String targetId, ReactionType reactionType) {
        boolean isAdded = toggleReaction(targetType, targetId, reactionType);
        // Blocking I/O - virtual thread yields here
        long count = getReactionCount(targetType, targetId, reactionType);
        
        return ReactionToggleResult.builder()
                .isAdded(isAdded)
                .count(count)
                .build();
    }
    
    /**
     * Get reaction count for a target.
     * 
     * Virtual Thread Best Practice: Uses synchronous blocking I/O operation.
     * Virtual threads yield during database query, enabling high concurrency.
     */
    @Override
    public long getReactionCount(String targetType, String targetId, ReactionType reactionType) {
        // Blocking I/O - virtual thread yields here
        return reactionRepository.countByTargetTypeAndTargetIdAndReactionType(targetType, targetId, reactionType);
    }
    
    /**
     * Check if current user has reacted to target.
     * 
     * Virtual Thread Best Practice: Uses synchronous blocking I/O operations.
     * Virtual threads yield during database queries, enabling high concurrency.
     */
    @Override
    public boolean hasUserReacted(String targetType, String targetId) {
        try {
            // Blocking I/O - virtual thread yields here
            User currentUser = userUtilService.getCurrentUser();
            // Blocking I/O - virtual thread yields here
            return reactionRepository.existsByTargetTypeAndTargetIdAndUser(targetType, targetId, currentUser);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Cập nhật points cho comment owner.
     * Let exception propagate to ensure transaction rollback on failure.
     * 
     * Virtual Thread Best Practice: Uses synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     */
    private void updateCommentOwnerPoints(String commentId, int pointsChange) {
        // Blocking I/O - virtual thread yields here
        Optional<Comment> commentOpt = commentRepository.findById(commentId);
        if (commentOpt.isPresent()) {
            Comment comment = commentOpt.get();
            String commentOwnerId = comment.getUser().getId();
            
            // Blocking I/O - virtual thread yields here
            if (pointsChange > 0) {
                userStatsService.incrementPoints(commentOwnerId, pointsChange);
                log.info("Increased {} points for comment owner: {}", pointsChange, commentOwnerId);
            } else {
                userStatsService.decrementPoints(commentOwnerId, Math.abs(pointsChange));
                log.info("Decreased {} points for comment owner: {}", Math.abs(pointsChange), commentOwnerId);
            }
        }
    }
}
