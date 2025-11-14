package com.se.hub.application.projectmanagementservice.codegrader.service.impl;

import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderMessages;
import com.se.hub.application.projectmanagementservice.codegrader.service.IRepositorySessionService;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class RepositorySessionService implements IRepositorySessionService {

    private static final Duration SESSION_TTL = Duration.ofHours(6);

    private final Map<String, SessionInfoImpl> sessions = new ConcurrentHashMap<>();

    @Override
    public String createSession(String repositoryUrl, String repositoryPath) {
        Objects.requireNonNull(repositoryUrl, "repositoryUrl must not be null");
        Objects.requireNonNull(repositoryPath, "repositoryPath must not be null");

        cleanupExpiredSessions();

        String sessionId = UUID.randomUUID().toString();
        SessionInfoImpl session = new SessionInfoImpl(sessionId, repositoryUrl, repositoryPath, LocalDateTime.now());
        sessions.put(sessionId, session);
        return sessionId;
    }

    @Override
    public SessionInfo getSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return null;
        }

        cleanupExpiredSessions();

        SessionInfoImpl session = sessions.get(sessionId);
        if (session == null) {
            return null;
        }

        if (session.isExpired()) {
            sessions.remove(sessionId);
            return null;
        }

        session.touch();
        return session;
    }

    @Override
    public void removeSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        sessions.remove(sessionId);
    }

    @Override
    public SessionInfo getSessionOrThrow(String sessionId) {
        SessionInfo session = getSession(sessionId);
        if (session == null) {
            throw new AppException(CodeGraderMessages.SESSION_NOT_FOUND_CODE, CodeGraderMessages.SESSION_NOT_FOUND_MESSAGE);
        }
        return session;
    }

    private void cleanupExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        sessions.entrySet().removeIf(entry -> entry.getValue().isExpired(now));
    }

    private static final class SessionInfoImpl implements SessionInfo {
        private final String sessionId;
        private final String repositoryUrl;
        private final String repositoryPath;
        private final LocalDateTime createdAt;
        private volatile LocalDateTime lastAccessedAt;

        private SessionInfoImpl(String sessionId, String repositoryUrl, String repositoryPath, LocalDateTime createdAt) {
            this.sessionId = sessionId;
            this.repositoryUrl = repositoryUrl;
            this.repositoryPath = repositoryPath;
            this.createdAt = createdAt;
            this.lastAccessedAt = createdAt;
        }

        @Override
        public String getSessionId() {
            return sessionId;
        }

        @Override
        public String getRepositoryUrl() {
            return repositoryUrl;
        }

        @Override
        public String getRepositoryPath() {
            return repositoryPath;
        }

        @Override
        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        @Override
        public LocalDateTime getLastAccessedAt() {
            return lastAccessedAt;
        }

        @Override
        public void setLastAccessedAt(LocalDateTime lastAccessedAt) {
            this.lastAccessedAt = lastAccessedAt;
        }

        private void touch() {
            setLastAccessedAt(LocalDateTime.now());
        }

        private boolean isExpired() {
            return isExpired(LocalDateTime.now());
        }

        private boolean isExpired(LocalDateTime referenceTime) {
            return lastAccessedAt.plus(SESSION_TTL).isBefore(referenceTime);
        }
    }
}

