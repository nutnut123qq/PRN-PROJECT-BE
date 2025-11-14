package com.se.hub.application.projectmanagementservice.chatmanagement.service.impl;

import com.se.hub.application.projectmanagementservice.chatmanagement.constant.ChatConstant;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.*;
import com.se.hub.application.projectmanagementservice.chatmanagement.service.ChatRealtimeService;
import com.se.hub.application.projectmanagementservice.chatmanagement.constant.ChatMessageConstant;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.configuration.websocket.WebSocketSessionManager;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Implementation of ChatRealtimeService
 * Handles all WebSocket broadcasting for realtime chat features
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatRealtimeServiceImpl implements ChatRealtimeService {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;
    private final WebSocketSessionManager sessionManager;
    
    @Override
    public void broadcastMessage(MessageResponse messageResponse, String senderId, String receiverId, String conversationId) {
        log.info("📤 Broadcasting message: messageId={}, conversationId={}, senderId={}, receiverId={}", 
            messageResponse.getId(), conversationId, senderId, receiverId);

        WebSocketMessage<MessageResponse> wsMessage = WebSocketMessage.<MessageResponse>builder()
            .type(ChatConstant.MESSAGE_TYPE_MESSAGE)
            .data(messageResponse)
            .timestamp(System.currentTimeMillis())
            .build();

        // Send to receiver's sessions
        sendToUserSessions(receiverId, ChatConstant.WEBSOCKET_QUEUE_MESSAGES, wsMessage, "receiver");
        
        // Also send to sender for confirmation
        sendToUserSessions(senderId, ChatConstant.WEBSOCKET_QUEUE_MESSAGES, wsMessage, "sender");
        
        log.info("✅ Message broadcasted successfully to both users");
    }
    
    /**
     * Send message to all active sessions of a user
     * Uses topic-based routing: /topic/chat/user/{userId}/messages
     * This bypasses Spring's user destination routing which has issues with SimpleBroker
     */
    private <T> void sendToUserSessions(String userId, String destination, WebSocketMessage<T> message, String userRole) {
        Set<String> sessions = sessionManager.getUserSessions(userId);
        
        if (sessions.isEmpty()) {
            log.warn("⚠️ No active sessions for {} userId={}, message will not be delivered", userRole, userId);
            return;
        }
        
        log.info("📡 Sending to {}: userId={}, activeSessions={}", userRole, userId, sessions.size());
        
        // Use topic-based routing instead of user-specific routing
        // Client subscribes to /topic/chat/user/{userId}/messages
        String topicDestination = "/topic/chat/user/" + userId + destination;
        
        try {
            messagingTemplate.convertAndSend(topicDestination, message);
            log.info("  ✅ Sent to topic: {} ({} active sessions)", topicDestination, sessions.size());
        } catch (Exception e) {
            log.error("  ❌ Failed to send to topic {}: {}", topicDestination, e.getMessage(), e);
        }
    }
    
    @Override
    public void broadcastConversationUpdate(ConversationResponse conversationResponse, String conversationId, String userId1, String userId2) {
        log.debug("Broadcasting conversation update: conversationId={}", conversationId);
        
        // Wrap in WebSocketMessage format
        WebSocketMessage<ConversationResponse> wsMessage = WebSocketMessage.<ConversationResponse>builder()
            .type(ChatConstant.MESSAGE_TYPE_CONVERSATION_UPDATE)
            .data(conversationResponse)
            .timestamp(System.currentTimeMillis())
            .build();
        
        // Broadcast to conversation topic (both users subscribe to this)
        String topic = ChatConstant.WEBSOCKET_TOPIC_CONVERSATIONS_PREFIX + conversationId;
        messagingTemplate.convertAndSend(topic, wsMessage);
        
        // Also send via user sessions for reliability
        sendToUserSessions(userId1, ChatConstant.WEBSOCKET_QUEUE_CONVERSATION_UPDATE, wsMessage, "user1");
        sendToUserSessions(userId2, ChatConstant.WEBSOCKET_QUEUE_CONVERSATION_UPDATE, wsMessage, "user2");
        
        log.debug("Conversation update broadcasted successfully");
    }
    
    @Override
    public void broadcastTypingIndicator(TypingEventResponse typingEventResponse, String conversationId) {
        log.debug("Broadcasting typing indicator: conversationId={}, userId={}, isTyping={}", 
            conversationId, typingEventResponse.getUserId(), typingEventResponse.getIsTyping());
        
        // Wrap in WebSocketMessage format
        WebSocketMessage<TypingEventResponse> wsMessage = WebSocketMessage.<TypingEventResponse>builder()
            .type(ChatConstant.MESSAGE_TYPE_TYPING)
            .data(typingEventResponse)
            .timestamp(System.currentTimeMillis())
            .build();
        
        // Broadcast to typing topic
        String topic = ChatConstant.WEBSOCKET_TOPIC_TYPING_PREFIX + conversationId;
        messagingTemplate.convertAndSend(topic, wsMessage);
        
        log.debug("Typing indicator broadcasted successfully");
    }
    
    @Override
    public void broadcastReadReceipt(ReadReceiptResponse readReceiptResponse, String conversationId) {
        log.debug("Broadcasting read receipt: conversationId={}, userId={}", 
            conversationId, readReceiptResponse.getUserId());
        
        // Wrap in WebSocketMessage format
        WebSocketMessage<ReadReceiptResponse> wsMessage = WebSocketMessage.<ReadReceiptResponse>builder()
            .type(ChatConstant.MESSAGE_TYPE_READ)
            .data(readReceiptResponse)
            .timestamp(System.currentTimeMillis())
            .build();
        
        // Broadcast to read receipt topic
        String topic = ChatConstant.WEBSOCKET_TOPIC_READ_PREFIX + conversationId;
        messagingTemplate.convertAndSend(topic, wsMessage);
        
        log.debug("Read receipt broadcasted successfully");
    }
    
    @Override
    public void sendUnreadCountUpdate(String userId, Long unreadCount) {
        log.debug("Sending unread count update: userId={}, unreadCount={}", userId, unreadCount);
        
        UnreadCountResponse response = UnreadCountResponse.builder()
            .unreadCount(unreadCount)
            .build();
        
        // Wrap in WebSocketMessage format
        WebSocketMessage<UnreadCountResponse> wsMessage = WebSocketMessage.<UnreadCountResponse>builder()
            .type(ChatConstant.MESSAGE_TYPE_UNREAD_COUNT)
            .data(response)
            .timestamp(System.currentTimeMillis())
            .build();
        
        // Send to user sessions
        sendToUserSessions(userId, ChatConstant.WEBSOCKET_QUEUE_UNREAD_COUNT, wsMessage, "user");
        
        log.debug("Unread count update sent successfully");
    }
    
    @Override
    public void broadcastUserStatus(String userId, Boolean isOnline) {
        log.debug("Broadcasting user status: userId={}, isOnline={}", userId, isOnline);
        
        // Create status response
        UserStatusResponse statusResponse = UserStatusResponse.builder()
            .userId(userId)
            .isOnline(isOnline)
            .timestamp(System.currentTimeMillis())
            .build();
        
        // Wrap in WebSocketMessage format
        WebSocketMessage<UserStatusResponse> wsMessage = WebSocketMessage.<UserStatusResponse>builder()
            .type(ChatConstant.MESSAGE_TYPE_STATUS)
            .data(statusResponse)
            .timestamp(System.currentTimeMillis())
            .build();
        
        // Broadcast to status topic
        String topic = ChatConstant.WEBSOCKET_TOPIC_STATUS_PREFIX + userId;
        messagingTemplate.convertAndSend(topic, wsMessage);
        
        log.debug("User status broadcasted successfully");
    }
}

