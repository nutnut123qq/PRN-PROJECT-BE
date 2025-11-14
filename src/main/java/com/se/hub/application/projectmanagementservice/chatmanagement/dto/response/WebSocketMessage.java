package com.se.hub.application.projectmanagementservice.chatmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Wrapper for WebSocket messages
 * Provides consistent structure for all WebSocket events
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage<T> {
    
    /**
     * Message type: MESSAGE, TYPING, READ, CONVERSATION_UPDATE, UNREAD_COUNT, STATUS
     */
    private String type;
    
    /**
     * Message payload data
     */
    private T data;
    
    /**
     * Timestamp when the message was created
     */
    private Long timestamp;
}

