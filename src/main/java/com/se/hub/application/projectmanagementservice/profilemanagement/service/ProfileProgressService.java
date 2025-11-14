package com.se.hub.application.projectmanagementservice.profilemanagement.service;

public interface ProfileProgressService {
    void updatePoints(int pointDelta);
    void updateExamsDone();
    void updateCmtCount();
    void updateDocsUploaded();
    void updatePostsUploaded();
    void updatePostShared();
    void updateLevel(String userId);
    void updateAchievements(String userId);
}
