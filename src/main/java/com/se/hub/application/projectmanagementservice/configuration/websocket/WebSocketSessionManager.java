package com.se.hub.application.projectmanagementservice.configuration.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages WebSocket session mappings for user-specific message routing.
 * Tracks userId -> sessionId relationships to enable direct session-based messaging.
 */
@Component
@Slf4j
public class WebSocketSessionManager {

    // userId -> Set of sessionIds (one user can have multiple sessions)
    private final Map<String, Set<String>> userSessions = new ConcurrentHashMap<>();
    
    // sessionId -> userId (reverse mapping)
    private final Map<String, String> sessionUsers = new ConcurrentHashMap<>();

    /**
     * Register a new session for a user
     */
    public void addSession(String userId, String sessionId) {
        log.info("🔗 Registering WebSocket session: userId={}, sessionId={}", userId, sessionId);
        
        userSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(sessionId);
        sessionUsers.put(sessionId, userId);
        
        log.debug("📊 Total active sessions for user {}: {}", userId, userSessions.get(userId).size());
    }

    /**
     * Remove a session when disconnected
     */
    public void removeSession(String sessionId) {
        String userId = sessionUsers.remove(sessionId);
        
        if (userId != null) {
            Set<String> sessions = userSessions.get(userId);
            if (sessions != null) {
                sessions.remove(sessionId);
                if (sessions.isEmpty()) {
                    userSessions.remove(userId);
                    log.info("🔌 User {} fully disconnected (no remaining sessions)", userId);
                } else {
                    log.info("🔌 Session removed for user {}: sessionId={}, remaining={}", 
                        userId, sessionId, sessions.size());
                }
            }
        } else {
            log.warn("⚠️ Attempted to remove unknown session: {}", sessionId);
        }
    }

    /**
     * Get all active session IDs for a user
     */
    public Set<String> getUserSessions(String userId) {
        Set<String> sessions = userSessions.get(userId);
        return sessions != null ? new HashSet<>(sessions) : Collections.emptySet();
    }

    /**
     * Check if user has any active sessions
     */
    public boolean isUserOnline(String userId) {
        Set<String> sessions = userSessions.get(userId);
        return sessions != null && !sessions.isEmpty();
    }

    /**
     * Get userId from sessionId
     */
    public String getUserIdFromSession(String sessionId) {
        return sessionUsers.get(sessionId);
    }

    /**
     * Get total active sessions count
     */
    public int getTotalActiveSessions() {
        return sessionUsers.size();
    }

    /**
     * Get total online users count
     */
    public int getTotalOnlineUsers() {
        return userSessions.size();
    }
}
