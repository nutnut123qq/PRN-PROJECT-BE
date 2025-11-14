package com.se.hub.application.projectmanagementservice.chatmanagement.controller;

import com.se.hub.application.projectmanagementservice.chatmanagement.dto.request.ReadReceiptRequest;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.request.SendMessageRequest;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.request.TypingEventRequest;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.ReadReceiptResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.TypingEventResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.service.ChatService;
import com.se.hub.application.projectmanagementservice.chatmanagement.service.ChatRealtimeService;
import com.se.hub.application.projectmanagementservice.configuration.websocket.WebSocketConnectionInterceptor;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserUtilService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

/**
 * WebSocket Controller for realtime chat features
 * Handles all WebSocket message mappings for chat functionality
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketController {
    
    private final ChatService chatService;
    private final ChatRealtimeService chatRealtimeService;
    private final UserUtilService userUtilService;
    private final UserRepository userRepository;
    private final WebSocketConnectionInterceptor connectionInterceptor;
    
    /**
     * Send a message via WebSocket
     * Endpoint: /app/chat/message/send
     */
    @MessageMapping("/chat/message/send")
    public void sendMessage(@Valid @Payload SendMessageRequest request, SimpMessageHeaderAccessor headerAccessor) {
        try {
            // Get user from WebSocket session instead of SecurityContext
            String senderId = getUserIdFromHeader(headerAccessor);
            String sessionId = headerAccessor.getSessionId();
            
            log.info("WebSocket message send request: senderId={}, receiverId={}, sessionId={}", 
                senderId, request.getReceiverId(), sessionId);
            
            // Register connection if not already registered
            if (sessionId != null) {
                connectionInterceptor.registerConnection(senderId, sessionId);
            }
            
            // Send message via service (which will handle broadcasting)
            chatService.sendMessage(senderId, request);
        } catch (Exception e) {
            throw e;
        }
    }
    
    /**
     * Extract userId from WebSocket message header
     */
    private String getUserIdFromHeader(SimpMessageHeaderAccessor headerAccessor) {
        java.security.Principal principal = headerAccessor.getUser();
        if (principal != null && principal instanceof org.springframework.security.authentication.UsernamePasswordAuthenticationToken) {
            org.springframework.security.authentication.UsernamePasswordAuthenticationToken auth = 
                (org.springframework.security.authentication.UsernamePasswordAuthenticationToken) principal;
            Object principalObj = auth.getPrincipal();
            if (principalObj instanceof org.springframework.security.core.userdetails.UserDetails) {
                String userId = ((org.springframework.security.core.userdetails.UserDetails) principalObj).getUsername();
                return userId; // Username is now user ID
            }
        }
        throw new com.se.hub.application.common.exception.AppException(
            com.se.hub.application.projectmanagementservice.usermanagement.constant.UserConstant.TOKEN_INVALID_CODE,
            com.se.hub.application.projectmanagementservice.usermanagement.constant.UserConstant.TOKEN_INVALID
        );
    }
    
    /**
     * Start typing indicator
     * Endpoint: /app/chat/typing/start
     */
    @MessageMapping("/chat/typing/start")
    public void startTyping(@Valid @Payload TypingEventRequest request, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromHeader(headerAccessor);
        String sessionId = headerAccessor.getSessionId();
        
        log.debug("Typing started: userId={}, conversationId={}, sessionId={}", 
            userId, request.getConversationId(), sessionId);
        
        // Get user info
        User user = userRepository.findById(userId)
            .orElse(null);
        
        if (user != null) {
            TypingEventResponse response = TypingEventResponse.builder()
                .conversationId(request.getConversationId())
                .userId(userId)
                .userName(user.getProfile() != null ? user.getProfile().getFullName() : user.getId())
                .isTyping(true)
                .build();
            
            chatRealtimeService.broadcastTypingIndicator(response, request.getConversationId());
        }
    }
    
    /**
     * Stop typing indicator
     * Endpoint: /app/chat/typing/stop
     */
    @MessageMapping("/chat/typing/stop")
    public void stopTyping(@Valid @Payload TypingEventRequest request, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromHeader(headerAccessor);
        String sessionId = headerAccessor.getSessionId();
        
        log.debug("Typing stopped: userId={}, conversationId={}, sessionId={}", 
            userId, request.getConversationId(), sessionId);
        
        // Get user info
        User user = userRepository.findById(userId)
            .orElse(null);
        
        if (user != null) {
            TypingEventResponse response = TypingEventResponse.builder()
                .conversationId(request.getConversationId())
                .userId(userId)
                .userName(user.getProfile() != null ? user.getProfile().getFullName() : user.getId())
                .isTyping(false)
                .build();
            
            chatRealtimeService.broadcastTypingIndicator(response, request.getConversationId());
        }
    }
    
    /**
     * Mark messages as read via WebSocket
     * Endpoint: /app/chat/message/read
     */
    @MessageMapping("/chat/message/read")
    public void markAsRead(@Valid @Payload ReadReceiptRequest request, SimpMessageHeaderAccessor headerAccessor) {
        String userId = getUserIdFromHeader(headerAccessor);
        String sessionId = headerAccessor.getSessionId();
        
        log.info("WebSocket mark as read request: userId={}, conversationId={}, sessionId={}", 
            userId, request.getConversationId(), sessionId);
        
        // Mark as read via service
        chatService.markAsRead(userId, request.getConversationId());
        
        // Broadcast read receipt
        ReadReceiptResponse response = ReadReceiptResponse.builder()
            .conversationId(request.getConversationId())
            .userId(userId)
            .readAt(System.currentTimeMillis())
            .build();
        
        chatRealtimeService.broadcastReadReceipt(response, request.getConversationId());
    }
}

