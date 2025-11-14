package com.se.hub.application.projectmanagementservice.chatmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypingEventRequest {
    
    @NotNull(message = "Conversation ID is required")
    private String conversationId;
    
    @NotNull(message = "Is typing flag is required")
    private Boolean isTyping;
}

