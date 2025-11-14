package com.se.hub.application.projectmanagementservice.chatmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypingEventResponse {
    private String conversationId;
    private String userId;
    private String userName;
    private Boolean isTyping;
}

