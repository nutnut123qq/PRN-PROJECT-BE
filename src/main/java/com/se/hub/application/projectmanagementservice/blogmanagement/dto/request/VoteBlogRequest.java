package com.se.hub.application.projectmanagementservice.blogmanagement.dto.request;

import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogValidationMessages;
import com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VoteBlogRequest {
    @NotNull(message = BlogValidationMessages.VOTE_TYPE_REQUIRED)
    private VoteType voteType;
}

