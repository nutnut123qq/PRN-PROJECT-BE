package com.se.hub.application.projectmanagementservice.chatmanagement.constant;

/**
 * Business constants for Chat Management
 */
public final class ChatConstant {
    
    // WebSocket Configuration - User-specific queues
    // When using convertAndSendToUser(), Spring adds /user/{sessionId}/ prefix automatically
    // So "/messages" becomes "/user/{sessionId}/queue/messages" (queue prefix from broker config)
    public static final String WEBSOCKET_QUEUE_MESSAGES = "/messages";
    public static final String WEBSOCKET_QUEUE_UNREAD_COUNT = "/unread-count";
    public static final String WEBSOCKET_QUEUE_CONVERSATION_UPDATE = "/conversation-update";
    
    // WebSocket Topics - Broadcast topics
    public static final String WEBSOCKET_TOPIC_CONVERSATIONS_PREFIX = "/topic/chat/conversations/";
    public static final String WEBSOCKET_TOPIC_TYPING_PREFIX = "/topic/chat/typing/";
    public static final String WEBSOCKET_TOPIC_READ_PREFIX = "/topic/chat/read/";
    public static final String WEBSOCKET_TOPIC_STATUS_PREFIX = "/topic/chat/status/";
    
    // WebSocket Message Types
    public static final String MESSAGE_TYPE_MESSAGE = "MESSAGE";
    public static final String MESSAGE_TYPE_TYPING = "TYPING";
    public static final String MESSAGE_TYPE_READ = "READ";
    public static final String MESSAGE_TYPE_CONVERSATION_UPDATE = "CONVERSATION_UPDATE";
    public static final String MESSAGE_TYPE_UNREAD_COUNT = "UNREAD_COUNT";
    public static final String MESSAGE_TYPE_STATUS = "STATUS";
    
    // Typing Indicator
    public static final long TYPING_INDICATOR_TIMEOUT_MS = 3000; // 3 seconds
    
    // Message Constraints
    public static final int MAX_MESSAGE_LENGTH = 5000;
    
    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    
    private ChatConstant() {
        // Utility class - prevent instantiation
    }
}

