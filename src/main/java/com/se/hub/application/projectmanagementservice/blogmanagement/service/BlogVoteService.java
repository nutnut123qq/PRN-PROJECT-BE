package com.se.hub.application.projectmanagementservice.blogmanagement.service;

import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.VoteBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.BlogVoteStatsResponse;

public interface BlogVoteService {
    
    BlogVoteStatsResponse voteBlog(String blogId, VoteBlogRequest request);
    
    void unvoteBlog(String blogId);
    
    BlogVoteStatsResponse getVoteStats(String blogId);
}
