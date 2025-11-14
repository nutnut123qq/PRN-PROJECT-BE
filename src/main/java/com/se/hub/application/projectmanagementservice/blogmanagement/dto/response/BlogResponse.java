package com.se.hub.application.projectmanagementservice.blogmanagement.dto.response;

import com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BlogResponse {
    private String id;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private String title;
    private String content;
    private String imageUrl;
    private Boolean isApproved;
    private String categoryId;
    private String categoryName;
    private Integer semester;
    private Integer cmtCount;
    private Integer reactCount;
    private Integer viewCount;
    private String userId;
    private String username;
    private String avtUrl;  // Avatar của người đăng blog
    private Long upvoteCount;
    private Long downvoteCount;
    private VoteType userVote;
}

