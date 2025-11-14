package com.se.hub.application.projectmanagementservice.codegrader.service.impl;

import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderConstants;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderMessages;
import com.se.hub.application.projectmanagementservice.codegrader.service.ICodeGraderRateLimitService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CodeGraderRateLimitService implements ICodeGraderRateLimitService {
    
    private final ConcurrentHashMap<String, AtomicInteger> userConcurrentSessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, UserRateLimit> userRateLimits = new ConcurrentHashMap<>();
    private final AtomicInteger globalConcurrentSessions = new AtomicInteger(0);
    
    private static final int MAX_CONCURRENT_SESSIONS_PER_USER = CodeGraderConstants.MAX_CONCURRENT_SESSIONS_PER_USER;
    private static final int MAX_REQUESTS_PER_MINUTE_PER_USER = CodeGraderConstants.MAX_REQUESTS_PER_MINUTE_PER_USER;
    private static final int MAX_GLOBAL_CONCURRENT_SESSIONS = CodeGraderConstants.MAX_GLOBAL_CONCURRENT_SESSIONS;
    
    public void acquireSession(String userId) {
        if (globalConcurrentSessions.get() >= MAX_GLOBAL_CONCURRENT_SESSIONS) {
            throw new AppException(
                CodeGraderMessages.CONCURRENT_LIMIT_EXCEEDED_CODE,
                CodeGraderMessages.SYSTEM_OVERLOAD_MESSAGE
            );
        }
        
        AtomicInteger userSessions = userConcurrentSessions.computeIfAbsent(userId, k -> new AtomicInteger(0));
        if (userSessions.get() >= MAX_CONCURRENT_SESSIONS_PER_USER) {
            throw new AppException(
                CodeGraderMessages.CONCURRENT_LIMIT_EXCEEDED_CODE,
                CodeGraderMessages.USER_CONCURRENT_LIMIT_MESSAGE
            );
        }
        
        checkRateLimit(userId);
        
        userSessions.incrementAndGet();
        globalConcurrentSessions.incrementAndGet();
    }
    
    public void releaseSession(String userId) {
        AtomicInteger userSessions = userConcurrentSessions.get(userId);
        if (userSessions != null) {
            int remaining = userSessions.decrementAndGet();
            if (remaining <= 0) {
                userConcurrentSessions.remove(userId);
            }
        }
        
        globalConcurrentSessions.decrementAndGet();
    }
    
    private void checkRateLimit(String userId) {
        UserRateLimit rateLimit = userRateLimits.computeIfAbsent(userId, k -> new UserRateLimit());
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneMinuteAgo = now.minusMinutes(1);
        
        rateLimit.getRequestTimes().removeIf(time -> time.isBefore(oneMinuteAgo));
        
        if (rateLimit.getRequestTimes().size() >= MAX_REQUESTS_PER_MINUTE_PER_USER) {
            throw new AppException(
                CodeGraderMessages.RATE_LIMIT_EXCEEDED_CODE,
                CodeGraderMessages.USER_RATE_LIMIT_MESSAGE
            );
        }
        
        rateLimit.getRequestTimes().add(now);
    }
    
    public UsageStats getUsageStats() {
        return UsageStats.builder()
                .globalConcurrentSessions(globalConcurrentSessions.get())
                .maxGlobalSessions(MAX_GLOBAL_CONCURRENT_SESSIONS)
                .activeUsers(userConcurrentSessions.size())
                .systemLoadPercentage((double) globalConcurrentSessions.get() / MAX_GLOBAL_CONCURRENT_SESSIONS * 100)
                .build();
    }
    
    @lombok.Data
    private static class UserRateLimit {
        private final java.util.List<LocalDateTime> requestTimes = new java.util.concurrent.CopyOnWriteArrayList<>();
    }
    
    @lombok.Data
    @lombok.Builder
    public static class UsageStats implements ICodeGraderRateLimitService.UsageStats {
        private int globalConcurrentSessions;
        private int maxGlobalSessions;
        private int activeUsers;
        private double systemLoadPercentage;
    }
}
