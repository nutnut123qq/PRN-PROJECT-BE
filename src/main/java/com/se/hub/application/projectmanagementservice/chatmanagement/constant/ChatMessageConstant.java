package com.se.hub.application.projectmanagementservice.chatmanagement.constant;

/**
 * Message description constants for Chat Management API responses
 */
public final class ChatMessageConstant {
    
    // Success Messages
    public static final String MESSAGE_SENT_SUCCESSFULLY = "Message sent successfully";
    public static final String CONVERSATIONS_RETRIEVED_SUCCESSFULLY = "Conversations retrieved successfully";
    public static final String MESSAGES_RETRIEVED_SUCCESSFULLY = "Messages retrieved successfully";
    public static final String MESSAGES_MARKED_AS_READ = "Messages marked as read";
    public static final String UNREAD_COUNT_RETRIEVED_SUCCESSFULLY = "Unread count retrieved successfully";
    
    // Error Messages
    public static final String SENDER_NOT_FOUND = "Sender not found";
    public static final String RECEIVER_NOT_FOUND = "Receiver not found";
    public static final String CONVERSATION_NOT_FOUND = "Conversation not found";
    public static final String ACCESS_DENIED = "You don't have access to this conversation";
    public static final String CANNOT_SEND_TO_SELF = "Cannot send message to yourself";
    public static final String MESSAGE_CONTENT_TOO_LONG = "Message content exceeds maximum length";
    public static final String MESSAGE_SENT_FAILED = "Failed to send message";
    public static final String CONVERSATIONS_RETRIEVED_FAILED = "Failed to retrieve conversations";
    public static final String MESSAGES_RETRIEVED_FAILED = "Failed to retrieve messages";
    public static final String MARK_AS_READ_FAILED = "Failed to mark messages as read";
    public static final String UNREAD_COUNT_RETRIEVED_FAILED = "Failed to retrieve unread count";
    
    private ChatMessageConstant() {
        // Utility class - prevent instantiation
    }
}

