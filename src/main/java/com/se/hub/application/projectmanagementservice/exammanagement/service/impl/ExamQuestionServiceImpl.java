package com.se.hub.application.projectmanagementservice.exammanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.AnswerRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.enumeration.QuestionType;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.QuestionRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.SaveQuestionsRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.QuestionResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.ExamAnswer;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.ExamQuestion;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.ExamQuestionMapper;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamQuestionRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.service.ExamQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamQuestionServiceImpl implements ExamQuestionService {

    private final ExamQuestionRepository examQuestionRepository;
    private final ExamRepository examRepository;
    private final ExamQuestionMapper examQuestionMapper;

    /**
     * Save questions for an exam.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * The synchronous approach is preferred over async patterns with virtual threads.
     */
    @Override
    @Transactional
    public void saveQuestions(String examId, SaveQuestionsRequest request) {
        // Blocking I/O - virtual thread yields here
        // Verify exam exists
        examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Blocking I/O - virtual thread yields here
        // Delete existing questions for this exam
        examQuestionRepository.deleteByExamId(examId);
        examQuestionRepository.flush();

        // Create new questions
        List<ExamQuestion> questions = new ArrayList<>();
        
        for (QuestionRequest dto : request.getQuestions()) {
            ExamQuestion question = new ExamQuestion();
            question.setExamId(examId);
            question.setQuestionText(dto.getQuestionText());
            question.setQuestionType(dto.getQuestionType() != null ? dto.getQuestionType() : QuestionType.SINGLE_CHOICE.name());
            question.setCorrectAnswers(String.join(",", dto.getCorrectAnswers()));

            // Create answers
            List<ExamAnswer> answers = new ArrayList<>();
            for (AnswerRequest answerDto : dto.getAnswers()) {
                ExamAnswer answer = new ExamAnswer();
                answer.setExamQuestion(question);
                answer.setLabel(answerDto.getLabel());
                answer.setContent(answerDto.getContent());
                answers.add(answer);
            }
            
            question.setAnswers(answers);
            questions.add(question);
        }

        // Blocking I/O - virtual thread yields here
        // Save all questions
        examQuestionRepository.saveAll(questions);
    }

    /**
     * Get all questions for an exam with answers.
     * 
     * Virtual Thread Best Practice: Uses @Transactional(readOnly = true) with synchronous
     * blocking I/O. The JOIN FETCH query avoids N+1 problem while virtual threads handle
     * concurrency automatically through yielding during database operations.
     */
    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestions(String examId) {
        // Blocking I/O - virtual thread yields here
        // Verify exam exists
        examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Blocking I/O - virtual thread yields here during query execution
        // Uses JOIN FETCH to avoid N+1 query problem
        List<ExamQuestion> questions = examQuestionRepository.findByExamIdWithAnswers(examId);

        return examQuestionMapper.toListQuestionResponse(questions);
    }
}

