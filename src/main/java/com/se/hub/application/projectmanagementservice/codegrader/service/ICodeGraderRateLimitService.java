package com.se.hub.application.projectmanagementservice.codegrader.service;

public interface ICodeGraderRateLimitService {
    
    void acquireSession(String userId);
    
    void releaseSession(String userId);
    
    UsageStats getUsageStats();
    
    interface UsageStats {
        int getGlobalConcurrentSessions();
        int getMaxGlobalSessions();
        int getActiveUsers();
        double getSystemLoadPercentage();
    }
}
