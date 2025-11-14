package com.se.hub.application.projectmanagementservice.interactionmanagement.repository;

import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, String> {
    
    @Query("SELECT DISTINCT c FROM Comment c " +
           "LEFT JOIN FETCH c.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE c.targetType = :targetType AND c.targetId = :targetId AND c.parentComment IS NULL AND c.isDeleted = false " +
           "ORDER BY c.createdDate DESC")
    Page<Comment> findByTargetTypeAndTargetId(@Param("targetType") String targetType, @Param("targetId") String targetId, Pageable pageable);
    
    @Query("SELECT DISTINCT c FROM Comment c " +
           "LEFT JOIN FETCH c.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE c.parentComment.id = :parentCommentId AND c.isDeleted = false " +
           "ORDER BY c.createdDate ASC")
    List<Comment> findRepliesByParentCommentId(@Param("parentCommentId") String parentCommentId);
    
    /**
     * Find replies by parent comment ID with limit to prevent loading all replies.
     * This prevents memory issues when a comment has many replies.
     */
    @Query(value = "SELECT DISTINCT c.* FROM comment c " +
           "LEFT JOIN \"user\" u ON c.user_id = u.id " +
           "LEFT JOIN profile p ON u.id = p.user_id " +
           "WHERE c.parent_comment_id = :parentCommentId AND c.is_deleted = false " +
           "ORDER BY c.created_date ASC " +
           "LIMIT :limit", nativeQuery = true)
    List<Comment> findRepliesByParentCommentIdWithLimit(@Param("parentCommentId") String parentCommentId, @Param("limit") int limit);
    
    /**
     * Batch load replies for multiple parent comments in a single query.
     * This prevents N+1 query problem when loading comments with their replies.
     */
    @Query("SELECT DISTINCT c FROM Comment c " +
           "LEFT JOIN FETCH c.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE c.parentComment.id IN :parentCommentIds AND c.isDeleted = false " +
           "ORDER BY c.parentComment.id, c.createdDate ASC")
    List<Comment> findRepliesByParentCommentIds(@Param("parentCommentIds") List<String> parentCommentIds);
    
    long countByTargetTypeAndTargetIdAndIsDeletedFalse(String targetType, String targetId);
    
    void deleteByTargetTypeAndTargetId(String targetType, String targetId);
}
