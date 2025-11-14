package com.se.hub.application.projectmanagementservice.lessonmanagement.repository;

import com.se.hub.application.projectmanagementservice.lessonmanagement.Entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, String> {
    
    List<Lesson> findByDocumentIdOrderByLessonOrderAsc(String documentId);
    
    void deleteByDocumentId(String documentId);
    
    long countByDocumentId(String documentId);
}
