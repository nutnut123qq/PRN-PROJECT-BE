package com.se.hub.application.projectmanagementservice.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {
    private List<BlogSearchResult> blogs;
    private List<DocumentSearchResult> documents;
    private List<ExamSearchResult> finalExams;
    private List<PracticalExamSearchResult> practicalExams;
    private List<UserSearchResult> users;
    private String keyword;
    private Long totalResults;
}
