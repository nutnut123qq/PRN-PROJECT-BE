package com.se.hub.application.projectmanagementservice.administration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogStatsResponse {
    private Long totalBlogs;
    private Long blogsToday;
    private Long blogsThisWeek;
    private Long blogsThisMonth;
}
