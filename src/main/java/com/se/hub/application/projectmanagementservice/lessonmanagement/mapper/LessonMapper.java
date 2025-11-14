package com.se.hub.application.projectmanagementservice.lessonmanagement.mapper;

import com.se.hub.application.projectmanagementservice.lessonmanagement.Entity.Lesson;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.response.LessonResponse;
import org.springframework.stereotype.Component;

@Component
public class LessonMapper {

    public LessonResponse toResponse(Lesson lesson) {
        return LessonResponse.builder()
                .id(lesson.getId())
                .lessonName(lesson.getLessonName())
                .link(lesson.getLink())
                .documentId(lesson.getDocument() != null ? lesson.getDocument().getId() : null)
                .documentName(lesson.getDocument() != null ? lesson.getDocument().getDocumentName() : null)
                .lessonOrder(lesson.getLessonOrder())
                .createdDate(lesson.getCreatedDate())
                .updatedDate(lesson.getUpdatedDate())
                .build();
    }
}
