package com.se.hub.application.projectmanagementservice.configuration.websocket;

import com.se.hub.application.projectmanagementservice.chatmanagement.service.ChatRealtimeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Interceptor to track WebSocket connections and manage online/offline status
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketConnectionInterceptor {
    
    private final ChatRealtimeService chatRealtimeService;
    
    // Track active connections: userId -> Set of sessionIds
    private final Map<String, CopyOnWriteArraySet<String>> activeConnections = new ConcurrentHashMap<>();
    
    /**
     * Handle WebSocket connection established
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        log.info("WebSocket connection established: sessionId={}", sessionId);
        
        // Try to get userId from session attributes or headers
        // Note: In production, you should authenticate the user during connection
        // For now, we'll get it from the session when messages are sent
    }
    
    /**
     * Handle WebSocket disconnection
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        log.info("WebSocket connection closed: sessionId={}", sessionId);
        
        // Find and remove the session from active connections
        String userId = findUserIdBySessionId(sessionId);
        if (userId != null) {
            removeConnection(userId, sessionId);
            
            // If user has no more active sessions, broadcast offline status
            if (!hasActiveConnections(userId)) {
                log.info("User went offline: userId={}", userId);
                chatRealtimeService.broadcastUserStatus(userId, false);
            }
        }
    }
    
    /**
     * Register a user connection
     * Called when user successfully connects and we have their userId
     */
    public void registerConnection(String userId, String sessionId) {
        activeConnections.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(sessionId);
        log.info("User connection registered: userId={}, sessionId={}, totalSessions={}", 
            userId, sessionId, activeConnections.get(userId).size());
        
        // If this is the first session for this user, broadcast online status
        if (activeConnections.get(userId).size() == 1) {
            log.info("User came online: userId={}", userId);
            chatRealtimeService.broadcastUserStatus(userId, true);
        }
    }
    
    /**
     * Remove a user connection
     */
    public void removeConnection(String userId, String sessionId) {
        CopyOnWriteArraySet<String> sessions = activeConnections.get(userId);
        if (sessions != null) {
            sessions.remove(sessionId);
            log.info("User connection removed: userId={}, sessionId={}, remainingSessions={}", 
                userId, sessionId, sessions.size());
            
            // If no more sessions, remove the user entry
            if (sessions.isEmpty()) {
                activeConnections.remove(userId);
            }
        }
    }
    
    /**
     * Check if user has active connections
     */
    public boolean hasActiveConnections(String userId) {
        CopyOnWriteArraySet<String> sessions = activeConnections.get(userId);
        return sessions != null && !sessions.isEmpty();
    }
    
    /**
     * Get number of active sessions for a user
     */
    public int getActiveSessionCount(String userId) {
        CopyOnWriteArraySet<String> sessions = activeConnections.get(userId);
        return sessions != null ? sessions.size() : 0;
    }
    
    /**
     * Find userId by sessionId
     * This is a helper method - in production, you should maintain a sessionId -> userId mapping
     */
    private String findUserIdBySessionId(String sessionId) {
        for (Map.Entry<String, CopyOnWriteArraySet<String>> entry : activeConnections.entrySet()) {
            if (entry.getValue().contains(sessionId)) {
                return entry.getKey();
            }
        }
        return null;
    }
}

