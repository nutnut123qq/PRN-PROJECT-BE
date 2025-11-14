package com.se.hub.application.projectmanagementservice.exammanagement.service;

import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.SaveQuestionsRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.QuestionResponse;

import java.util.List;

public interface ExamQuestionService {
    void saveQuestions(String examId, SaveQuestionsRequest request);
    List<QuestionResponse> getQuestions(String examId);
}

