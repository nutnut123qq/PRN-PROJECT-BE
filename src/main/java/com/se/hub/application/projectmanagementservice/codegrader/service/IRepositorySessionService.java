package com.se.hub.application.projectmanagementservice.codegrader.service;

import java.time.LocalDateTime;

public interface IRepositorySessionService {
    
    String createSession(String repositoryUrl, String repositoryPath);
    
    SessionInfo getSession(String sessionId);
    
    void removeSession(String sessionId);
    
    SessionInfo getSessionOrThrow(String sessionId);
    
    interface SessionInfo {
        String getSessionId();
        String getRepositoryUrl();
        String getRepositoryPath();
        LocalDateTime getCreatedAt();
        LocalDateTime getLastAccessedAt();
        void setLastAccessedAt(LocalDateTime lastAccessedAt);
    }
}
