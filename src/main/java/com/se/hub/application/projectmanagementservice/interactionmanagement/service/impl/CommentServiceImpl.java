package com.se.hub.application.projectmanagementservice.interactionmanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.request.CreateCommentRequest;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.request.UpdateCommentRequest;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response.CommentResponse;
import com.se.hub.application.projectmanagementservice.interactionmanagement.constant.CommentConstant;
import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Comment;
import com.se.hub.application.projectmanagementservice.interactionmanagement.mapper.CommentMapper;
import com.se.hub.application.projectmanagementservice.interactionmanagement.repository.CommentRepository;
import com.se.hub.application.projectmanagementservice.interactionmanagement.enumration.TargetType;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.CommentService;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserUtilService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Service
@Slf4j
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final UserUtilService userUtilService;
    private final UserStatsService userStatsService;
    private final BlogService blogService;
    
    public CommentServiceImpl(
            CommentRepository commentRepository,
            CommentMapper commentMapper,
            UserUtilService userUtilService,
            UserStatsService userStatsService,
            @Lazy BlogService blogService
    ) {
        this.commentRepository = commentRepository;
        this.commentMapper = commentMapper;
        this.userUtilService = userUtilService;
        this.userStatsService = userStatsService;
        this.blogService = blogService;
    }
    
    /**
     * Create a new comment.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * The synchronous approach is preferred over async patterns with virtual threads.
     */
    @Override
    @Transactional
    public CommentResponse createComment(CreateCommentRequest request) {
        log.info("[DEBUG-COMMENT] createComment called - targetType: {}, targetId: {}", 
                request.getTargetType(), request.getTargetId());
        
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        log.info("[DEBUG-COMMENT] Current user: {}", currentUser.getId());
        
        Comment comment = Comment.builder()
                .user(currentUser)
                .targetType(request.getTargetType())
                .targetId(request.getTargetId())
                .content(request.getContent())
                .isDeleted(false)
                .build();
        
        // Set parent comment if this is a reply
        if (StringUtils.hasText(request.getParentCommentId())) {
            // Blocking I/O - virtual thread yields here
            Optional<Comment> parentComment = commentRepository.findById(request.getParentCommentId());
            if (parentComment.isPresent()) {
                comment.setParentComment(parentComment.get());
                log.info("[DEBUG-COMMENT] This is a reply to comment: {}", request.getParentCommentId());
            }
        }
        
        // Blocking I/O - virtual thread yields here
        Comment savedComment = commentRepository.save(comment);
        log.info("[DEBUG-COMMENT] Comment saved with id: {}", savedComment.getId());
        
        // Auto increment cmtCount for the user
        // Let exception propagate to ensure transaction rollback on failure
        log.info("[DEBUG-COMMENT] Calling incrementCommentCount for userId: {}", currentUser.getId());
        userStatsService.incrementCommentCount(currentUser.getId());
        log.info("[DEBUG-COMMENT] ✓ Successfully incremented comment count for user: {}", currentUser.getId());
        
        // Update blog comment count if target is a blog (atomic increment)
        // Let exception propagate to ensure transaction rollback on failure
        if (TargetType.BLOG.name().equalsIgnoreCase(request.getTargetType())) {
            log.info("[DEBUG-COMMENT] Incrementing blog comment count for blogId: {}", request.getTargetId());
            blogService.incrementCommentCount(request.getTargetId(), 1);
        }
        
        log.info("[DEBUG-COMMENT] createComment completed successfully");
        return commentMapper.toResponse(savedComment);
    }
    
    /**
     * Update an existing comment.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     */
    @Override
    @Transactional
    public CommentResponse updateComment(String commentId, UpdateCommentRequest request) {
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        
        // Blocking I/O - virtual thread yields here
        Optional<Comment> commentOpt = commentRepository.findById(commentId);
        if (commentOpt.isEmpty()) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "Comment not found");
        }
        
        Comment comment = commentOpt.get();
        
        // Check if current user is the owner OR has ADMIN/STAFF role
        boolean isOwner = comment.getUser().getId().equals(currentUser.getId());
        boolean isAdminOrStaff = hasAdminOrStaffRole();
        
        if (!isOwner && !isAdminOrStaff) {
            throw new AppException(MessageCodeConstant.M007_FORBIDDEN, "You are not allowed to update this comment");
        }
        
        if (StringUtils.hasText(request.getContent())) {
            comment.setContent(request.getContent());
        }
        
        // Blocking I/O - virtual thread yields here
        Comment updatedComment = commentRepository.save(comment);
        return commentMapper.toResponse(updatedComment);
    }
    
    /**
     * Delete a comment (soft delete).
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     */
    @Override
    @Transactional
    public void deleteComment(String commentId) {
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        
        // Blocking I/O - virtual thread yields here
        Optional<Comment> commentOpt = commentRepository.findById(commentId);
        if (commentOpt.isEmpty()) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "Comment not found");
        }
        
        Comment comment = commentOpt.get();
        
        // Check if current user is the owner OR has ADMIN/STAFF role
        boolean isOwner = comment.getUser().getId().equals(currentUser.getId());
        boolean isAdminOrStaff = hasAdminOrStaffRole();
        
        if (!isOwner && !isAdminOrStaff) {
            throw new AppException(MessageCodeConstant.M007_FORBIDDEN, "You are not allowed to delete this comment");
        }
        
        // Soft delete
        comment.setDeleted(true);
        // Blocking I/O - virtual thread yields here
        commentRepository.save(comment);
        
        // Update blog comment count if target is a blog (atomic decrement)
        // Blocking I/O - virtual thread yields here
        if (TargetType.BLOG.name().equalsIgnoreCase(comment.getTargetType())) {
            blogService.incrementCommentCount(comment.getTargetId(), -1);
        }
    }
    
    /**
     * Get comment by ID with replies.
     * 
     * Virtual Thread Best Practice: Uses synchronous blocking I/O operations.
     * Virtual threads yield during database queries, allowing high concurrency.
     */
    @Override
    public CommentResponse getCommentById(String commentId) {
        // Blocking I/O - virtual thread yields here
        Optional<Comment> commentOpt = commentRepository.findById(commentId);
        if (commentOpt.isEmpty() || commentOpt.get().isDeleted()) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "Comment not found");
        }
        
        Comment comment = commentOpt.get();
        // Blocking I/O - virtual thread yields here
        List<Comment> replies = commentRepository.findRepliesByParentCommentId(commentId);
        
        // Limit replies to prevent loading too many replies
        List<Comment> limitedReplies = replies.stream()
                .limit(CommentConstant.MAX_REPLIES_PER_COMMENT)
                .collect(Collectors.toList());
        
        return commentMapper.toResponseWithReplies(comment, limitedReplies);
    }
    
    /**
     * Get comments by target with pagination and batch-loaded replies.
     * 
     * Virtual Thread Best Practice: Uses synchronous blocking I/O with batch queries to prevent N+1 problem.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * The batch loading approach reduces database round trips while maintaining virtual thread benefits.
     */
    @Override
    public PagingResponse<CommentResponse> getCommentsByTarget(String targetType, String targetId, PagingRequest pagingRequest) {
        Sort sort = PagingUtil.createSort(pagingRequest);
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );
        
        // Blocking I/O - virtual thread yields here during database query
        Page<Comment> commentPage = commentRepository.findByTargetTypeAndTargetId(targetType, targetId, pageRequest);
        
        // Batch load all replies in a single query to prevent N+1 query problem
        List<String> commentIds = commentPage.getContent().stream()
                .map(Comment::getId)
                .collect(Collectors.toList());
        
        // Blocking I/O - virtual thread yields here during batch query
        // Group replies by parent comment ID
        Map<String, List<Comment>> repliesMap = commentIds.isEmpty() 
                ? Collections.emptyMap()
                : commentRepository.findRepliesByParentCommentIds(commentIds).stream()
                        .collect(Collectors.groupingBy(c -> c.getParentComment().getId()));
        
        // Map replies to comments, limiting replies per comment to prevent memory issues
        List<CommentResponse> commentResponses = commentPage.getContent().stream()
                .map(comment -> {
                    List<Comment> replies = repliesMap.getOrDefault(comment.getId(), Collections.emptyList());
                    // Limit replies to prevent loading too many replies per comment
                    List<Comment> limitedReplies = replies.stream()
                            .limit(CommentConstant.MAX_REPLIES_PER_COMMENT)
                            .collect(Collectors.toList());
                    return commentMapper.toResponseWithReplies(comment, limitedReplies);
                })
                .collect(Collectors.toList());
        
        return new PagingResponse<>(commentResponses, pagingRequest, commentPage.getTotalElements());
    }
    
    /**
     * Delete all comments by target (for cascade delete).
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during database operations, enabling high concurrency.
     */
    @Override
    @Transactional
    public void deleteAllByTarget(String targetType, String targetId) {
        // Blocking I/O - virtual thread yields here
        commentRepository.deleteByTargetTypeAndTargetId(targetType, targetId);
    }
    
    /**
     * Check if current user has ADMIN or STAFF role
     */
    private boolean hasAdminOrStaffRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN") || authority.equals("ROLE_STAFF"));
    }
}
