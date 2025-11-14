package com.se.hub.application.projectmanagementservice.profilemanagement.controller;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.UserStatsResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ContributionActivityResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import com.se.hub.application.projectmanagementservice.profilemanagement.mapper.UserStatsMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import com.se.hub.application.common.utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/user-stats")
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "User Stats Management", description = "APIs for managing user statistics")
public class UserStatsController {
    UserStatsService userStatsService;
    UserStatsMapper userStatsMapper;

    @PostMapping("/increment-exam")
    @Operation(summary = "Increment exam stats", description = "Increment points and examsDone when user completes an exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats incremented successfully"),
            @ApiResponse(responseCode = "404", description = "User stats not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<GenericResponse<UserStatsResponse>> incrementExamStats(
            @Parameter(description = "Points to add", required = true)
            @RequestParam int points) {
        
        String currentUserId = JwtUtil.getCurrentUserId();
        var userStats = userStatsService.incrementExamStats(currentUserId, points);
        UserStatsResponse data = userStatsMapper.toUserStatsResponse(userStats);

        GenericResponse<UserStatsResponse> response = GenericResponse.<UserStatsResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/increment-comment")
    @Operation(summary = "Increment comment count", description = "Increment comment count when user makes a comment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comment count incremented successfully"),
            @ApiResponse(responseCode = "404", description = "User stats not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<GenericResponse<UserStatsResponse>> incrementCommentCount() {
        String currentUserId = JwtUtil.getCurrentUserId();
        var userStats = userStatsService.incrementCommentCount(currentUserId);
        UserStatsResponse data = userStatsMapper.toUserStatsResponse(userStats);

        GenericResponse<UserStatsResponse> response = GenericResponse.<UserStatsResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/increment-posts/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Increment posts uploaded", description = "Increment postsUploaded when admin approves a post (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Posts uploaded incremented successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "404", description = "User stats not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<GenericResponse<UserStatsResponse>> incrementPostsUploaded(
            @Parameter(description = "User ID whose post was approved", required = true)
            @PathVariable String userId) {
        
        var userStats = userStatsService.incrementPostsUploaded(userId);
        UserStatsResponse data = userStatsMapper.toUserStatsResponse(userStats);

        GenericResponse<UserStatsResponse> response = GenericResponse.<UserStatsResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/contribution-activities")
    @Operation(summary = "Get contribution activities", 
              description = "Get user's contribution activities grouped by day for a specific year. Only counts approved blogs.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Activities retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<GenericResponse<ContributionActivityResponse>> getContributionActivities(
        @Parameter(description = "User ID (optional, defaults to current user)")
        @RequestParam(required = false) String userId,
        @Parameter(description = "Year to get activities (default: current year)")
        @RequestParam(required = false) int year) {
        
        try {
            // Default to current year if not provided
            if (year == 0) {
                year = java.time.Year.now().getValue();
            }
            
            // If userId not provided, get from JWT token
            String targetUserId = userId != null ? userId : JwtUtil.getCurrentUserId();
            
            if (targetUserId == null || targetUserId.isEmpty()) {
                throw new IllegalArgumentException("User ID cannot be null or empty");
            }
            
            ContributionActivityResponse data = userStatsService.getContributionActivities(targetUserId, year);
            
            if (data == null) {
                // Create empty response if service returns null
                data = ContributionActivityResponse.builder()
                    .year(year)
                    .totalContributions(0)
                    .months(new java.util.ArrayList<>())
                    .colorLevels(java.util.Arrays.asList(
                        "#ebedf0", "#0e4429", "#006d32", "#26a641", "#39d353"
                    ))
                    .build();
            }
            
            GenericResponse<ContributionActivityResponse> response = GenericResponse.<ContributionActivityResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                    .messageCode(MessageCodeConstant.M001_SUCCESS)
                    .messageDetail(MessageConstant.SUCCESS)
                    .build())
                .data(data)
                .build();
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Log error and return error response
            org.slf4j.LoggerFactory.getLogger(UserStatsController.class)
                .error("Error getting contribution activities", e);
            
            GenericResponse<ContributionActivityResponse> errorResponse = GenericResponse.<ContributionActivityResponse>builder()
                .isSuccess(false)
                .message(MessageDTO.builder()
                    .messageCode(MessageCodeConstant.M026_FAIL)
                    .messageDetail(e.getMessage() != null ? e.getMessage() : "Failed to get contribution activities")
                    .build())
                .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
