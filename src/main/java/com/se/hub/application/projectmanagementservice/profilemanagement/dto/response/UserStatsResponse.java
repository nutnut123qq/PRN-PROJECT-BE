package com.se.hub.application.projectmanagementservice.profilemanagement.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

/**
 * UserStats response DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserStatsResponse {
    String id;
    int points;
    int examsDone;
    int cmtCount; // comment count
    int docsUploaded; // documents uploaded  
    int postsUploaded;
    int postShared; // posts shared
}
