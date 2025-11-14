package com.se.hub.application.projectmanagementservice.search.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.search.dto.SearchResponse;
import com.se.hub.application.projectmanagementservice.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class SearchController {
    
    private final SearchService searchService;
    
    @GetMapping
    public ResponseEntity<GenericResponse<SearchResponse>> search(
            @RequestParam(required = false) String keyword) {
        
        log.info("Search request received with keyword: {}", keyword);
        
        SearchResponse searchResponse = searchService.search(keyword);
        
        GenericResponse<SearchResponse> response = GenericResponse.<SearchResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode("SEARCH_SUCCESS")
                        .messageDetail("Search completed successfully")
                        .build())
                .isSuccess(true)
                .data(searchResponse)
                .build();
        
        return ResponseEntity.ok(response);
    }
}
