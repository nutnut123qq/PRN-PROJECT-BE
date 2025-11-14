package com.se.hub.application.projectmanagementservice.profilemanagement.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;


/**
 * Achievement response DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AchievementResponse {
    String id;
    String achievementType;
    int minExamsDone;
    int minPoints;
    int minCmtCount;
    int minDocsUploaded;
    int minPostsUploaded;
    int minPostShared;
    String createdDate;
    String updatedDate;
}


