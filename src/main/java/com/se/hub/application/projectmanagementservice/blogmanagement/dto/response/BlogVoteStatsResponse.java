package com.se.hub.application.projectmanagementservice.blogmanagement.dto.response;

import com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlogVoteStatsResponse {
    private long upvoteCount;
    private long downvoteCount;
    private VoteType userVote; // null if user hasn't voted
}

