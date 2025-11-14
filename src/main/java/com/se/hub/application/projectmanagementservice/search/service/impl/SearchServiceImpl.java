package com.se.hub.application.projectmanagementservice.search.service.impl;

import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogRepository;
import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Document;
import com.se.hub.application.projectmanagementservice.documentmanagement.repository.DocumentRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.PracticalExam;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.PracticalExamRepository;
import com.se.hub.application.projectmanagementservice.search.dto.*;
import com.se.hub.application.projectmanagementservice.search.service.SearchService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {
    
    private final BlogRepository blogRepository;
    private final DocumentRepository documentRepository;
    private final ExamRepository examRepository;
    private final PracticalExamRepository practicalExamRepository;
    private final UserRepository userRepository;

    @Override
    public SearchResponse search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return SearchResponse.builder()
                    .keyword(keyword)
                    .totalResults(0L)
                    .blogs(List.of())
                    .documents(List.of())
                    .finalExams(List.of())
                    .practicalExams(List.of())
                    .users(List.of())
                    .build();
        }

        // Tìm kiếm blogs
        List<Blog> blogs = blogRepository.searchByKeyword(keyword);
        List<BlogSearchResult> blogResults = blogs.stream()
                .map(this::mapToBlogSearchResult)
                .collect(Collectors.toList());

        // Tìm kiếm documents
        List<Document> documents = documentRepository.searchByKeyword(keyword);
        List<DocumentSearchResult> documentResults = documents.stream()
                .map(this::mapToDocumentSearchResult)
                .collect(Collectors.toList());

        // Tìm kiếm final exams
        List<Exam> exams = examRepository.searchByKeyword(keyword);
        List<ExamSearchResult> examResults = exams.stream()
                .map(this::mapToExamSearchResult)
                .collect(Collectors.toList());

        // Tìm kiếm practical exams
        List<PracticalExam> practicalExams = practicalExamRepository.searchByKeyword(keyword);
        List<PracticalExamSearchResult> practicalExamResults = practicalExams.stream()
                .map(this::mapToPracticalExamSearchResult)
                .collect(Collectors.toList());

        // Tìm kiếm users
        List<User> users = userRepository.searchByKeyword(keyword);
        List<UserSearchResult> userResults = users.stream()
                .map(this::mapToUserSearchResult)
                .collect(Collectors.toList());

        long totalResults = (long) blogResults.size() + documentResults.size() + 
                           examResults.size() + practicalExamResults.size() + userResults.size();

        return SearchResponse.builder()
                .keyword(keyword)
                .totalResults(totalResults)
                .blogs(blogResults)
                .documents(documentResults)
                .finalExams(examResults)
                .practicalExams(practicalExamResults)
                .users(userResults)
                .build();
    }

    private BlogSearchResult mapToBlogSearchResult(Blog blog) {
        String displayName = "Unknown";
        if (blog.getUser() != null && blog.getUser().getProfile() != null) {
            displayName = getDisplayName(blog.getUser().getProfile());
        }
        
        return BlogSearchResult.builder()
                .id(blog.getId())
                .title(blog.getTitle())
                .content(truncateContent(blog.getContent(), 200))
                .imageUrl(blog.getImageUrl())
                .categoryName(blog.getCategory() != null ? blog.getCategory().getName() : null)
                .semester(blog.getSemester())
                .viewCount(blog.getViewCount())
                .reactCount(blog.getReactCount())
                .username(displayName)
                .avtUrl(blog.getUser() != null && blog.getUser().getProfile() != null ? 
                       blog.getUser().getProfile().getAvtUrl() : null)
                .createdDate(blog.getCreatedDate())
                .build();
    }
    
    /**
     * Get display name for user following priority: Full Name → Username → Email
     * @param profile Profile entity
     * @return Display name or "Unknown" if profile is null or all fields are empty
     */
    private String getDisplayName(com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile profile) {
        if (profile == null) {
            return "Unknown";
        }
        
        // Priority 1: Full Name
        if (profile.getFullName() != null && !profile.getFullName().trim().isEmpty()) {
            return profile.getFullName().trim();
        }
        // Priority 2: Username
        if (profile.getUsername() != null && !profile.getUsername().trim().isEmpty()) {
            return profile.getUsername().trim();
        }
        // Priority 3: Email
        if (profile.getEmail() != null && !profile.getEmail().trim().isEmpty()) {
            return profile.getEmail().trim();
        }
        
        return "Unknown";
    }

    private DocumentSearchResult mapToDocumentSearchResult(Document document) {
        Integer semester = null;
        if (document.getSemester() != null) {
            try {
                semester = Integer.parseInt(document.getSemester());
            } catch (NumberFormatException e) {
                // Semester is not a number, leave it as null
            }
        }
        
        return DocumentSearchResult.builder()
                .id(document.getId())
                .title(document.getDocumentName())
                .description(truncateContent(document.getDescript(), 150))
                .courseName(document.getMajor())
                .semester(semester)
                .uploadedBy(document.getUploadedBy())
                .createdDate(document.getCreatedDate())
                .build();
    }

    private ExamSearchResult mapToExamSearchResult(Exam exam) {
        Integer semester = null;
        if (exam.getSemester() != null) {
            try {
                semester = Integer.parseInt(exam.getSemester());
            } catch (NumberFormatException e) {
                // Semester is not a number, leave it as null
            }
        }
        
        return ExamSearchResult.builder()
                .id(exam.getId())
                .title(exam.getExamName())
                .description(truncateContent(exam.getDescript(), 150))
                .duration(null)  // Exam entity doesn't have duration field
                .totalQuestions(null)  // Would need to count from ExamQuestion
                .semester(semester)
                .createdDate(exam.getCreatedDate())
                .build();
    }

    private PracticalExamSearchResult mapToPracticalExamSearchResult(PracticalExam practicalExam) {
        return PracticalExamSearchResult.builder()
                .id(practicalExam.getId())
                .title(practicalExam.getExamId())  // Using examId as title
                .description(truncateContent(practicalExam.getContent(), 150))
                .duration(null)  // PracticalExam entity doesn't have duration field
                .semester(null)  // Would need to fetch from related Exam
                .createdDate(practicalExam.getCreatedDate())
                .build();
    }

    private UserSearchResult mapToUserSearchResult(User user) {
        Integer followerCount = null;
        if (user.getProfile() != null && user.getProfile().getUserStats() != null) {
            // Follower count would need a separate calculation
            followerCount = 0;
        }

        return UserSearchResult.builder()
                .id(user.getId())
                .username(user.getProfile() != null ? user.getProfile().getFullName() : user.getId())
                .email(user.getProfile() != null && user.getProfile().getEmail() != null ? user.getProfile().getEmail() : null)
                .avatarUrl(user.getProfile() != null ? user.getProfile().getAvtUrl() : null)
                .bio(null)  // Profile entity doesn't have bio field
                .followerCount(followerCount)
                .build();
    }

    private String truncateContent(String content, int maxLength) {
        if (content == null) {
            return null;
        }
        if (content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }
}
