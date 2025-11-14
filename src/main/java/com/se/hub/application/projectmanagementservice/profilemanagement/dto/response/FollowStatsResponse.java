package com.se.hub.application.projectmanagementservice.profilemanagement.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FollowStatsResponse {
    long followerCount;
    long followingCount;
    boolean isFollowing; // Người hiện tại có đang follow user này không
}
