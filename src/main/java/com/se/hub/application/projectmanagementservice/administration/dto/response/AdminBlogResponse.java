package com.se.hub.application.projectmanagementservice.administration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminBlogResponse {
    private String id;
    private String title;
    private String content;
    private String imageUrl;
    private Boolean isApproved;
    private String userId;
    private String username;
    private String avtUrl;  // Avatar của người đăng blog
    private String categoryId;
    private String categoryName;
    private Integer semester;
    private Integer cmtCount;
    private Integer reactCount;
    private Integer viewCount;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
