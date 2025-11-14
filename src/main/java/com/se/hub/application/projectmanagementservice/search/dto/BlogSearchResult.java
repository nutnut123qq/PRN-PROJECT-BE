package com.se.hub.application.projectmanagementservice.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogSearchResult {
    private String id;
    private String title;
    private String content;
    private String imageUrl;
    private String categoryName;
    private Integer semester;
    private Integer viewCount;
    private Integer reactCount;
    private String username;
    private String avtUrl;
    private LocalDateTime createdDate;
}
