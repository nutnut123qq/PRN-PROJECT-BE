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
public class ReadReceiptRequest {
    
    @NotNull(message = "Conversation ID is required")
    private String conversationId;
}

