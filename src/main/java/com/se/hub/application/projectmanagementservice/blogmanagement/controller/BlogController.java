package com.se.hub.application.projectmanagementservice.blogmanagement.controller;

import com.se.hub.application.common.controller.BaseController;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageCodes;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageConstants;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogValidationMessages;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.VoteBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.BlogResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.BlogVoteStatsResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogService;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogVoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Blog Controller.
 */
@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Blog Management", description = "APIs for managing blogs")
public class BlogController extends BaseController {
    
    private final BlogService blogService;
    private final BlogVoteService blogVoteService;
    
    /**
     * Create a new blog.
     */
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Create blog", description = "Create a new blog post")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOG_CREATED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<BlogResponse>> createBlog(@Valid @RequestBody CreateBlogRequest request) {
        BlogResponse data = blogService.createBlog(request);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_CREATE_DATA_SUCCESS);
    }
    
    /**
     * Update an existing blog.
     */
    @PutMapping("/{blogId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Update blog", description = "Update an existing blog post")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOG_UPDATED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_BLOG_ID),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_NOT_FOUND, description = BlogMessageConstants.API_BLOG_NOT_FOUND),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<BlogResponse>> updateBlog(
            @PathVariable String blogId,
            @Valid @RequestBody UpdateBlogRequest request) {
        BlogResponse data = blogService.updateBlog(blogId, request);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_UPDATE_DATA_SUCCESS);
    }
    
    /**
     * Get blog by ID.
     */
    @GetMapping("/{blogId}")
    @Operation(summary = "Get blog details", description = "Retrieve detailed information of a specific blog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOG_RETRIEVED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_BLOG_ID),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_NOT_FOUND, description = BlogMessageConstants.API_BLOG_NOT_FOUND),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<BlogResponse>> getBlogById(@PathVariable String blogId) {
        BlogResponse data = blogService.getBlogById(blogId);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
    
    /**
     * Delete a blog.
     */
    @DeleteMapping("/{blogId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Delete blog", description = "Delete a blog post")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOG_DELETED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_BLOG_ID),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_NOT_FOUND, description = BlogMessageConstants.API_BLOG_NOT_FOUND),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<Void>> deleteBlog(@PathVariable String blogId) {
        blogService.deleteBlog(blogId);
        return success(null, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_DELETE_DATA_SUCCESS);
    }
    
    /**
     * Get all blogs with pagination and filters.
     */
    @GetMapping
    @Operation(summary = "Get all blogs", description = "Retrieve paginated list of all blogs with optional filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOGS_RETRIEVED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<PagingResponse<BlogResponse>>> getAllBlogs(
            @RequestParam(required = false, defaultValue = "1") @Min(value = 1, message = BlogValidationMessages.PAGE_MIN_VALUE) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(value = 1, message = BlogValidationMessages.SIZE_MIN_VALUE) @Max(value = 100, message = BlogValidationMessages.SIZE_MAX_VALUE) int size,
            @RequestParam(required = false, defaultValue = "createdDate") String field,
            @RequestParam(required = false, defaultValue = "desc") String direction,
            @RequestParam(required = false) String searchText,
            @RequestParam(required = false) Integer semester,
            @RequestParam(required = false) String categoryId) {
        
        PagingRequest pagingRequest = new PagingRequest(page, size, new SortRequest(direction, field));
        PagingResponse<BlogResponse> data = blogService.getAllBlogs(searchText, semester, categoryId, pagingRequest);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
    
    /**
     * Get blogs by user ID with pagination.
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get blogs by user", description = "Retrieve paginated list of blogs created by a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOGS_RETRIEVED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<PagingResponse<BlogResponse>>> getBlogsByUserId(
            @PathVariable String userId,
            @RequestParam(required = false, defaultValue = "1") @Min(value = 1, message = BlogValidationMessages.PAGE_MIN_VALUE) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(value = 1, message = BlogValidationMessages.SIZE_MIN_VALUE) @Max(value = 100, message = BlogValidationMessages.SIZE_MAX_VALUE) int size,
            @RequestParam(required = false, defaultValue = "createdDate") String field,
            @RequestParam(required = false, defaultValue = "desc") String direction) {
        
        PagingRequest pagingRequest = new PagingRequest(page, size, new SortRequest(direction, field));
        PagingResponse<BlogResponse> data = blogService.getBlogsByUserId(userId, pagingRequest);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
    
    /**
     * Get most popular blogs with pagination.
     */
    @GetMapping("/popular")
    @Operation(summary = "Get most popular blogs", description = "Retrieve paginated list of most popular blogs sorted by view count")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOGS_RETRIEVED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<PagingResponse<BlogResponse>>> getMostPopularBlogs(
            @RequestParam(required = false, defaultValue = "1") @Min(value = 1, message = BlogValidationMessages.PAGE_MIN_VALUE) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(value = 1, message = BlogValidationMessages.SIZE_MIN_VALUE) @Max(value = 100, message = BlogValidationMessages.SIZE_MAX_VALUE) int size,
            @RequestParam(required = false, defaultValue = "viewCount") String field,
            @RequestParam(required = false, defaultValue = "desc") String direction) {
        
        PagingRequest pagingRequest = new PagingRequest(page, size, new SortRequest(direction, field));
        PagingResponse<BlogResponse> data = blogService.getMostPopularBlogs(pagingRequest);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
    
    /**
     * Get most liked blogs with pagination.
     */
    @GetMapping("/liked")
    @Operation(summary = "Get most liked blogs", description = "Retrieve paginated list of most liked blogs sorted by react count")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOGS_RETRIEVED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<PagingResponse<BlogResponse>>> getMostLikedBlogs(
            @RequestParam(required = false, defaultValue = "1") @Min(value = 1, message = BlogValidationMessages.PAGE_MIN_VALUE) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(value = 1, message = BlogValidationMessages.SIZE_MIN_VALUE) @Max(value = 100, message = BlogValidationMessages.SIZE_MAX_VALUE) int size,
            @RequestParam(required = false, defaultValue = "reactCount") String field,
            @RequestParam(required = false, defaultValue = "desc") String direction) {
        
        PagingRequest pagingRequest = new PagingRequest(page, size, new SortRequest(direction, field));
        PagingResponse<BlogResponse> data = blogService.getMostLikedBlogs(pagingRequest);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
    
    /**
     * Get latest blogs (limited to 5).
     */
    @GetMapping("/latest")
    @Operation(summary = "Get latest blogs", description = "Retrieve the 5 most recent blogs by creation date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOGS_RETRIEVED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<List<BlogResponse>>> getLatestBlogs() {
        List<BlogResponse> data = blogService.getLatestBlogs();
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
    
    /**
     * Vote on a blog (upvote or downvote).
     */
    @PostMapping("/{blogId}/vote")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Vote on blog", description = "Vote (upvote or downvote) on a blog post")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOG_VOTED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_BLOG_ID),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_NOT_FOUND, description = BlogMessageConstants.API_BLOG_NOT_FOUND),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<BlogVoteStatsResponse>> voteBlog(
            @PathVariable String blogId,
            @Valid @RequestBody VoteBlogRequest request) {
        log.debug("[BlogController] POST /api/blogs/{}/vote - Vote Type: {}", blogId, request.getVoteType());
        BlogVoteStatsResponse data = blogVoteService.voteBlog(blogId, request);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_SUCCESS);
    }
    
    /**
     * Remove vote from a blog.
     */
    @DeleteMapping("/{blogId}/vote")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = "Remove vote from blog", description = "Remove existing vote from a blog post")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_BLOG_UNVOTED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_BLOG_ID),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_NOT_FOUND, description = BlogMessageConstants.API_BLOG_NOT_FOUND),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<Void>> unvoteBlog(@PathVariable String blogId) {
        blogVoteService.unvoteBlog(blogId);
        return success(null, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_SUCCESS);
    }
    
    /**
     * Get vote statistics for a blog.
     */
    @GetMapping("/{blogId}/vote-stats")
    @Operation(summary = "Get vote statistics", description = "Retrieve vote statistics (upvotes, downvotes) for a specific blog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_OK, description = BlogMessageConstants.API_VOTE_STATS_RETRIEVED),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_BAD_REQUEST, description = BlogMessageConstants.API_INVALID_BLOG_ID),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_NOT_FOUND, description = BlogMessageConstants.API_BLOG_NOT_FOUND),
            @ApiResponse(responseCode = BlogMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = BlogMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<BlogVoteStatsResponse>> getVoteStats(@PathVariable String blogId) {
        BlogVoteStatsResponse data = blogVoteService.getVoteStats(blogId);
        return success(data, BlogMessageCodes.SUCCESS, BlogMessageConstants.MESSAGE_GET_DATA_SUCCESS);
    }
    
    /**
     * Build success response with default success message.
     */
}
