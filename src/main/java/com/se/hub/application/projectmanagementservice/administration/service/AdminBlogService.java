package com.se.hub.application.projectmanagementservice.administration.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateBlogRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminBlogResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.BlogStatsResponse;

public interface AdminBlogService {
    
    /**
     * Update blog by id
     *
     * @param id Blog id
     * @param request Update blog request
     * @return Updated blog
     */
    AdminBlogResponse updateBlog(String id, UpdateBlogRequest request);
    
    /**
     * Get blog by id
     *
     * @param id Blog id
     * @return Blog details
     */
    AdminBlogResponse getBlogById(String id);
    
    /**
     * Delete blog by id
     *
     * @param id Blog id
     */
    void deleteBlog(String id);
    
    /**
     * Get all blogs with pagination and filters
     *
     * @param searchText Search text (title or content)
     * @param author Filter by author username
     * @param pagingRequest Paging request
     * @return Paged blogs
     */
    PagingResponse<AdminBlogResponse> getAllBlogs(
            String searchText,
            String author,
            PagingRequest pagingRequest
    );
    
    /**
     * Get blog statistics
     *
     * @return Blog statistics
     */
    BlogStatsResponse getBlogStats();
    
    /**
     * Synchronize all blog counts (reactCount and cmtCount) from database
     */
    void syncAllBlogCounts();
    
    /**
     * Approve/Unapprove a blog by toggling its is_approved status
     *
     * @param id Blog id
     * @return Updated blog response
     */
    AdminBlogResponse approveBlog(String id);
}
