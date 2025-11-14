package com.se.hub.application.projectmanagementservice.lessonmanagement.service.impl;

import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Document;
import com.se.hub.application.projectmanagementservice.documentmanagement.repository.DocumentRepository;
import com.se.hub.application.projectmanagementservice.lessonmanagement.Entity.Lesson;
import com.se.hub.application.projectmanagementservice.lessonmanagement.constant.LessonMessageCodes;
import com.se.hub.application.projectmanagementservice.lessonmanagement.constant.LessonMessageConstants;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request.CreateLessonRequest;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request.UpdateLessonRequest;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.response.LessonResponse;
import com.se.hub.application.projectmanagementservice.lessonmanagement.mapper.LessonMapper;
import com.se.hub.application.projectmanagementservice.lessonmanagement.repository.LessonRepository;
import com.se.hub.application.projectmanagementservice.lessonmanagement.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final DocumentRepository documentRepository;
    private final LessonMapper lessonMapper;

    @Override
    @Transactional
    public LessonResponse createLesson(CreateLessonRequest request) {
        Document document = documentRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new AppException(
                        LessonMessageCodes.DOCUMENT_NOT_FOUND,
                        String.format(LessonMessageConstants.DOCUMENT_NOT_FOUND_MESSAGE, request.getDocumentId())
                ));

        Lesson lesson = new Lesson();
        lesson.setLessonName(request.getLessonName());
        lesson.setLink(request.getLink());
        lesson.setDocument(document);
        lesson.setLessonOrder(request.getLessonOrder());

        Lesson savedLesson = lessonRepository.save(lesson);
        return lessonMapper.toResponse(savedLesson);
    }

    @Override
    @Transactional
    public LessonResponse updateLesson(String id, UpdateLessonRequest request) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        LessonMessageCodes.LESSON_NOT_FOUND,
                        String.format(LessonMessageConstants.LESSON_NOT_FOUND_MESSAGE, id)
                ));

        lesson.setLessonName(request.getLessonName());
        lesson.setLink(request.getLink());
        lesson.setLessonOrder(request.getLessonOrder());

        Lesson updatedLesson = lessonRepository.save(lesson);
        return lessonMapper.toResponse(updatedLesson);
    }

    @Override
    @Transactional
    public void deleteLesson(String id) {
        if (!lessonRepository.existsById(id)) {
            throw new AppException(
                    LessonMessageCodes.LESSON_NOT_FOUND,
                    String.format(LessonMessageConstants.LESSON_NOT_FOUND_MESSAGE, id)
            );
        }
        lessonRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public LessonResponse getLessonById(String id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        LessonMessageCodes.LESSON_NOT_FOUND,
                        String.format(LessonMessageConstants.LESSON_NOT_FOUND_MESSAGE, id)
                ));
        return lessonMapper.toResponse(lesson);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonResponse> getLessonsByDocumentId(String documentId) {
        if (!documentRepository.existsById(documentId)) {
            throw new AppException(
                    LessonMessageCodes.DOCUMENT_NOT_FOUND,
                    String.format(LessonMessageConstants.DOCUMENT_NOT_FOUND_MESSAGE, documentId)
            );
        }

        List<Lesson> lessons = lessonRepository.findByDocumentIdOrderByLessonOrderAsc(documentId);
        return lessons.stream()
                .map(lessonMapper::toResponse)
                .collect(Collectors.toList());
    }
}
