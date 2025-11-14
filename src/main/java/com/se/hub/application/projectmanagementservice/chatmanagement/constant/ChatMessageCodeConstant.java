package com.se.hub.application.projectmanagementservice.chatmanagement.constant;

/**
 * Response code constants for Chat Management API responses
 */
public final class ChatMessageCodeConstant {
    
    // HTTP Response Codes
    public static final String RESPONSE_CODE_200 = "200";
    public static final String RESPONSE_CODE_400 = "400";
    public static final String RESPONSE_CODE_404 = "404";
    public static final String RESPONSE_CODE_403 = "403";
    
    // Message Codes for GenericResponse
    public static final String MESSAGE_SENT = "CHAT001";
    public static final String MESSAGE_SENT_FAILED = "CHAT002";
    public static final String CONVERSATIONS_RETRIEVED = "CHAT003";
    public static final String CONVERSATIONS_RETRIEVED_FAILED = "CHAT004";
    public static final String MESSAGES_RETRIEVED = "CHAT005";
    public static final String MESSAGES_RETRIEVED_FAILED = "CHAT006";
    public static final String MESSAGES_MARKED_AS_READ = "CHAT007";
    public static final String MARK_AS_READ_FAILED = "CHAT008";
    public static final String UNREAD_COUNT_RETRIEVED = "CHAT009";
    public static final String UNREAD_COUNT_RETRIEVED_FAILED = "CHAT010";
    
    private ChatMessageCodeConstant() {
        // Utility class - prevent instantiation
    }
}

