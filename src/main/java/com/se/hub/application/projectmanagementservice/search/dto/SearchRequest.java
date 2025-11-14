package com.se.hub.application.projectmanagementservice.search.dto;

import lombok.Data;

@Data
public class SearchRequest {
    private String keyword;
    private Integer page = 0;
    private Integer size = 10;
}
