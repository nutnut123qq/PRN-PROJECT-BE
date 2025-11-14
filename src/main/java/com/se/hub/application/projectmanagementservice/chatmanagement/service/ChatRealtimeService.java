package com.se.hub.application.projectmanagementservice.chatmanagement.service;

import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.*;

/**
 * Service for handling realtime WebSocket broadcasting
 * Separates realtime concerns from business logic
 */
public interface ChatRealtimeService {
    
    /**
     * Broadcast message to both sender and receiver
     * 
     * @param messageResponse The message response to broadcast
     * @param senderId The ID of the sender
     * @param receiverId The ID of the receiver
     * @param conversationId The ID of the conversation
     */
    void broadcastMessage(MessageResponse messageResponse, String senderId, String receiverId, String conversationId);
    
    /**
     * Broadcast conversation update to both users in the conversation
     * 
     * @param conversationResponse The conversation response to broadcast
     * @param conversationId The ID of the conversation
     * @param userId1 The ID of the first user
     * @param userId2 The ID of the second user
     */
    void broadcastConversationUpdate(ConversationResponse conversationResponse, String conversationId, String userId1, String userId2);
    
    /**
     * Broadcast typing indicator to conversation partner
     * 
     * @param typingEventResponse The typing event response
     * @param conversationId The ID of the conversation
     */
    void broadcastTypingIndicator(TypingEventResponse typingEventResponse, String conversationId);
    
    /**
     * Broadcast read receipt to conversation partner
     * 
     * @param readReceiptResponse The read receipt response
     * @param conversationId The ID of the conversation
     */
    void broadcastReadReceipt(ReadReceiptResponse readReceiptResponse, String conversationId);
    
    /**
     * Send unread count update to a specific user
     * 
     * @param userId The ID of the user
     * @param unreadCount The unread count
     */
    void sendUnreadCountUpdate(String userId, Long unreadCount);
    
    /**
     * Broadcast online/offline status to conversation partners
     * 
     * @param userId The ID of the user whose status changed
     * @param isOnline True if user is online, false if offline
     */
    void broadcastUserStatus(String userId, Boolean isOnline);
}

