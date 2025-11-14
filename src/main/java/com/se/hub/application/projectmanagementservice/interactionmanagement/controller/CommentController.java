package com.se.hub.application.projectmanagementservice.interactionmanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.interactionmanagement.constant.InteractionMessageCodeConstant;
import com.se.hub.application.projectmanagementservice.interactionmanagement.constant.InteractionMessageConstant;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.request.CreateCommentRequest;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.request.UpdateCommentRequest;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response.CommentResponse;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Comment Management Controller
 * Provides APIs for managing comments on blogs, documents, exams, and other content
 * 
 * Virtual Thread Best Practice: All endpoints run on virtual threads automatically
 * via Spring Boot global configuration. Methods return ResponseEntity directly
 * instead of CompletableFuture, making the code simpler and more performant.
 */
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Validated
@Tag(name = "Comment Management", description = "APIs for managing comments on blogs, documents, exams, and other content")
public class CommentController {
    
    private final CommentService commentService;
    
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Create comment", description = "Create a new comment on a target (blog, document, exam, etc.)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_200, description = InteractionMessageConstant.COMMENT_CREATED_SUCCESSFULLY),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_400, description = InteractionMessageConstant.INVALID_REQUEST_BODY)
    })
    public ResponseEntity<GenericResponse<CommentResponse>> createComment(@Valid @RequestBody CreateCommentRequest request) {
        CommentResponse data = commentService.createComment(request);
        
        GenericResponse<CommentResponse> response = GenericResponse.<CommentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(InteractionMessageCodeConstant.COMMENT_CREATED)
                        .messageDetail(InteractionMessageConstant.COMMENT_CREATED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{commentId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Update comment", description = "Update an existing comment. Only the comment owner or admin/staff can update.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_200, description = InteractionMessageConstant.COMMENT_UPDATED_SUCCESSFULLY),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_404, description = InteractionMessageConstant.COMMENT_NOT_FOUND),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_403, description = InteractionMessageConstant.FORBIDDEN_OPERATION),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_400, description = InteractionMessageConstant.INVALID_REQUEST_BODY)
    })
    public ResponseEntity<GenericResponse<CommentResponse>> updateComment(
            @PathVariable String commentId,
            @Valid @RequestBody UpdateCommentRequest request) {
        CommentResponse data = commentService.updateComment(commentId, request);
        
        GenericResponse<CommentResponse> response = GenericResponse.<CommentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(InteractionMessageCodeConstant.COMMENT_UPDATED)
                        .messageDetail(InteractionMessageConstant.COMMENT_UPDATED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{commentId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Delete comment", description = "Delete a comment (soft delete). Only the comment owner or admin/staff can delete.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_200, description = InteractionMessageConstant.COMMENT_DELETED_SUCCESSFULLY),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_404, description = InteractionMessageConstant.COMMENT_NOT_FOUND),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_403, description = InteractionMessageConstant.FORBIDDEN_OPERATION)
    })
    public ResponseEntity<GenericResponse<Void>> deleteComment(@PathVariable String commentId) {
        commentService.deleteComment(commentId);
        
        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(InteractionMessageCodeConstant.COMMENT_DELETED)
                        .messageDetail(InteractionMessageConstant.COMMENT_DELETED_SUCCESSFULLY)
                        .build())
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{commentId}")
    @Operation(summary = "Get comment by ID", description = "Retrieve a specific comment by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_200, description = InteractionMessageConstant.COMMENT_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_404, description = InteractionMessageConstant.COMMENT_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<CommentResponse>> getCommentById(@PathVariable String commentId) {
        CommentResponse data = commentService.getCommentById(commentId);
        
        GenericResponse<CommentResponse> response = GenericResponse.<CommentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(InteractionMessageCodeConstant.COMMENT_RETRIEVED)
                        .messageDetail(InteractionMessageConstant.COMMENT_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get comments by target", description = "Retrieve paginated comments for a specific target (blog, document, exam, etc.)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_200, description = InteractionMessageConstant.COMMENTS_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_400, description = InteractionMessageConstant.INVALID_REQUEST_PARAMETERS)
    })
    public ResponseEntity<GenericResponse<PagingResponse<CommentResponse>>> getCommentsByTarget(
            @RequestParam 
            @NotBlank(message = "Target type is required")
            @Pattern(regexp = "BLOG|EXAM|PRACTICAL_EXAM|DOCUMENT|COMMENT", message = "Target type must be one of: BLOG, EXAM, PRACTICAL_EXAM, DOCUMENT, COMMENT")
            String targetType,
            
            @RequestParam 
            @NotBlank(message = "Target ID is required")
            String targetId,
            
            @RequestParam(required = false, defaultValue = "1") 
            @Min(value = 1, message = "Page must be at least 1")
            int page,
            
            @RequestParam(required = false, defaultValue = "10") 
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = 100, message = "Size must not exceed 100")
            int size,
            
            @RequestParam(required = false, defaultValue = "createdDate")
            @Pattern(regexp = "createdDate|updatedDate", message = "Sort field must be 'createdDate' or 'updatedDate'")
            String field,
            
            @RequestParam(required = false, defaultValue = "desc")
            @Pattern(regexp = "asc|desc", message = "Sort direction must be 'asc' or 'desc'")
            String direction) {
        
        PagingRequest pagingRequest = new PagingRequest(page, size,
                new SortRequest(direction, field));
        
        PagingResponse<CommentResponse> data = commentService.getCommentsByTarget(targetType, targetId, pagingRequest);
        
        GenericResponse<PagingResponse<CommentResponse>> response = GenericResponse.<PagingResponse<CommentResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(InteractionMessageCodeConstant.COMMENTS_RETRIEVED)
                        .messageDetail(InteractionMessageConstant.COMMENTS_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(response);
    }
}
