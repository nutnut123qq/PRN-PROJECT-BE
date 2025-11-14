package com.se.hub.application.projectmanagementservice.blogmanagement.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.BlogResponse;

import java.util.List;

public interface BlogService {
    
    /**
     * Create new blog
     * @param request CreateBlogRequest
     * @return BlogResponse
     */
    BlogResponse createBlog(CreateBlogRequest request);
    
    /**
     * Update blog by id
     * @param blogId String
     * @param request UpdateBlogRequest
     * @return BlogResponse
     */
    BlogResponse updateBlog(String blogId, UpdateBlogRequest request);
    
    /**
     * Get blog by id
     * @param blogId String
     * @return BlogResponse
     */
    BlogResponse getBlogById(String blogId);
    
    /**
     * Delete blog by id
     * @param blogId String
     */
    void deleteBlog(String blogId);
    
    /**
     * Get all blogs with search and paging
     * @param searchText String
     * @param semester Integer
     * @param categoryId String
     * @param pagingRequest PagingRequest
     * @return PagingResponse<BlogResponse>
     */
    PagingResponse<BlogResponse> getAllBlogs(String searchText, Integer semester, String categoryId, PagingRequest pagingRequest);
    
    /**
     * Get blogs by user id
     * @param userId String
     * @param pagingRequest PagingRequest
     * @return PagingResponse<BlogResponse>
     */
    PagingResponse<BlogResponse> getBlogsByUserId(String userId, PagingRequest pagingRequest);
    
    /**
     * Get most popular blogs
     * @param pagingRequest PagingRequest
     * @return PagingResponse<BlogResponse>
     */
    PagingResponse<BlogResponse> getMostPopularBlogs(PagingRequest pagingRequest);
    
    /**
     * Get most liked blogs
     * @param pagingRequest PagingRequest
     * @return PagingResponse<BlogResponse>
     */
    PagingResponse<BlogResponse> getMostLikedBlogs(PagingRequest pagingRequest);
    
    /**
     * Increment view count
     * @param blogId String
     */
    void incrementViewCount(String blogId);
    
    /**
     * Get latest blogs (limited to 5)
     * @return List<BlogResponse>
     */
    List<BlogResponse> getLatestBlogs();
    
    /**
     * Update blog react count from blog_vote table
     * @param blogId String
     */
    void updateBlogReactCount(String blogId);
    
    /**
     * Update blog comment count from comment table
     * @param blogId String
     */
    void updateBlogCommentCount(String blogId);
    
    /**
     * Atomically increment or decrement comment count for a blog.
     * This prevents race conditions and avoids counting all comments.
     * @param blogId The blog ID
     * @param delta The change in comment count (positive for increment, negative for decrement)
     */
    void incrementCommentCount(String blogId, int delta);
}
