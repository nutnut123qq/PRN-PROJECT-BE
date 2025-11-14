package com.se.hub.application.projectmanagementservice.lessonmanagement.exception;

public class LessonNotFoundException extends RuntimeException {
    public LessonNotFoundException(String message) {
        super(message);
    }
}
