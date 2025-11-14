package com.se.hub.application.projectmanagementservice.administration.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.PracticalExamResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminPracticalExamService;
import com.se.hub.application.projectmanagementservice.administration.mapper.AdminPracticalExamMapper;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.PracticalExam;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.PracticalExamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminPracticalExamServiceImpl implements AdminPracticalExamService {

    private final PracticalExamRepository practicalExamRepository;
    private final ExamRepository examRepository;
    private final AdminPracticalExamMapper adminPracticalExamMapper;

    @Override
    public PracticalExamResponse getPracticalExamByExamId(String examId) {
        // Verify that the exam exists
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Get or create practical exam
        PracticalExam practicalExam = practicalExamRepository.findByExamId(examId)
                .orElseGet(() -> {
                    PracticalExam newPracticalExam = new PracticalExam();
                    newPracticalExam.setExamId(examId);
                    newPracticalExam.setContent("");
                    return newPracticalExam;
                });

        return adminPracticalExamMapper.toPracticalExamResponse(practicalExam);
    }

    @Override
    @Transactional
    public PracticalExamResponse createPracticalExam(CreatePracticalExamRequest request) {
        log.info("Creating practical exam for examId: {}", request.getExamId());

        // Verify that the exam exists
        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Check if practical exam already exists for this exam
        if (practicalExamRepository.existsByExamId(request.getExamId())) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "Practical exam already exists for this exam"
            );
        }

        PracticalExam practicalExam = new PracticalExam();
        practicalExam.setExamId(request.getExamId());
        practicalExam.setContent(request.getContent());

        PracticalExam savedPracticalExam = practicalExamRepository.save(practicalExam);
        log.info("Created practical exam with id: {}", savedPracticalExam.getId());

        return adminPracticalExamMapper.toPracticalExamResponse(savedPracticalExam);
    }

    @Override
    @Transactional
    public PracticalExamResponse updatePracticalExam(String examId, UpdatePracticalExamRequest request) {
        log.info("Updating practical exam for examId: {}", examId);

        // Verify that the exam exists
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Get or create practical exam
        PracticalExam practicalExam = practicalExamRepository.findByExamId(examId)
                .orElseGet(() -> {
                    PracticalExam newPracticalExam = new PracticalExam();
                    newPracticalExam.setExamId(examId);
                    return newPracticalExam;
                });

        practicalExam.setContent(request.getContent());

        PracticalExam updatedPracticalExam = practicalExamRepository.save(practicalExam);
        log.info("Updated practical exam with id: {}", updatedPracticalExam.getId());

        return adminPracticalExamMapper.toPracticalExamResponse(updatedPracticalExam);
    }

    @Override
    @Transactional
    public void deletePracticalExam(String examId) {
        log.info("Deleting practical exam for examId: {}", examId);

        if (!practicalExamRepository.existsByExamId(examId)) {
            throw new AppException(
                    MessageCodeConstant.M003_NOT_FOUND,
                    "Practical exam not found"
            );
        }

        practicalExamRepository.deleteByExamId(examId);
        log.info("Deleted practical exam for examId: {}", examId);
    }
}
