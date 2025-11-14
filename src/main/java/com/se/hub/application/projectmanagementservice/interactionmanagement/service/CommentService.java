package com.se.hub.application.projectmanagementservice.interactionmanagement.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.request.CreateCommentRequest;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.request.UpdateCommentRequest;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response.CommentResponse;

public interface CommentService {
    
    /**
     * Create new comment
     * @param request CreateCommentRequest
     * @return CommentResponse
     */
    CommentResponse createComment(CreateCommentRequest request);
    
    /**
     * Update comment by id
     * @param commentId String
     * @param request UpdateCommentRequest
     * @return CommentResponse
     */
    CommentResponse updateComment(String commentId, UpdateCommentRequest request);
    
    /**
     * Delete comment by id (soft delete)
     * @param commentId String
     */
    void deleteComment(String commentId);
    
    /**
     * Get comment by id
     * @param commentId String
     * @return CommentResponse
     */
    CommentResponse getCommentById(String commentId);
    
    /**
     * Get comments by target type and target id with paging
     * @param targetType String
     * @param targetId String
     * @param pagingRequest PagingRequest
     * @return PagingResponse<CommentResponse>
     */
    PagingResponse<CommentResponse> getCommentsByTarget(String targetType, String targetId, PagingRequest pagingRequest);
    
    /**
     * Delete all comments by target type and target id (for cascade delete)
     * @param targetType String
     * @param targetId String
     */
    void deleteAllByTarget(String targetType, String targetId);
}
