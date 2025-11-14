package com.se.hub.application.projectmanagementservice.lessonmanagement.service;

import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request.CreateLessonRequest;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request.UpdateLessonRequest;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.response.LessonResponse;

import java.util.List;

public interface LessonService {
    
    LessonResponse createLesson(CreateLessonRequest request);
    
    LessonResponse updateLesson(String id, UpdateLessonRequest request);
    
    void deleteLesson(String id);
    
    LessonResponse getLessonById(String id);
    
    List<LessonResponse> getLessonsByDocumentId(String documentId);
}
