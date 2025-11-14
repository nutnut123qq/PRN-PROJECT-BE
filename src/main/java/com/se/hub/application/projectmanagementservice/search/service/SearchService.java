package com.se.hub.application.projectmanagementservice.search.service;

import com.se.hub.application.projectmanagementservice.search.dto.SearchResponse;

public interface SearchService {
    SearchResponse search(String keyword);
}
