package com.se.hub.application.projectmanagementservice.profilemanagement.dto.response;

import com.se.hub.application.projectmanagementservice.profilemanagement.enumration.Gender;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Profile response DTO
 * Contains complete profile information including user level, stats, and achievements
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProfileResponse {
    //profile information
    String id;
    LocalDateTime createdDate;
    LocalDateTime updatedDate;
    String fullName;
    String phoneNum;
    String email;
    String avtUrl;
    Gender gender;
    String bio;
    String address;
    String website;
    String socialLinks; // JSON string containing social links
    java.time.LocalDate dateOfBirth;
    String major;
    String github;
    String web;
    
    //profile status flags
    Boolean isVerified;
    Boolean isBlocked;
    Boolean isActive;
    
    //user information
    String userId;
    String username;
    String userRole;
    String userStatus;
    
    //nested objects
    UserLevelResponse level;
    UserStatsResponse userStats;
    Set<AchievementResponse> achievements;
    
    //follow statistics
    Long followerCount;
    Long followingCount;
    Boolean isFollowing; // Current user có đang follow user này không
}
