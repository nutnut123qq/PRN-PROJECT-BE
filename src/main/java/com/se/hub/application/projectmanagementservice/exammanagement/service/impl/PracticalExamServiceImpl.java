package com.se.hub.application.projectmanagementservice.exammanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.PracticalExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.PracticalExam;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.PracticalExamMapper;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.PracticalExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.service.PracticalExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PracticalExamServiceImpl implements PracticalExamService {

    private final PracticalExamRepository practicalExamRepository;
    private final ExamRepository examRepository;
    private final PracticalExamMapper practicalExamMapper;

    /**
     * Get practical exam content by exam ID.
     * 
     * Virtual Thread Best Practice: Uses @Transactional(readOnly = true) with synchronous
     * blocking I/O operations. Virtual threads yield during database queries, allowing
     * high concurrency without blocking platform threads.
     */
    @Override
    @Transactional(readOnly = true)
    public PracticalExamResponse getPracticalExamByExamId(String examId) {
        // Blocking I/O - virtual thread yields here
        // Verify that the exam exists
        examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Blocking I/O - virtual thread yields here
        // Get or create practical exam
        PracticalExam practicalExam = practicalExamRepository.findByExamId(examId)
                .orElseGet(() -> {
                    PracticalExam newPracticalExam = new PracticalExam();
                    newPracticalExam.setExamId(examId);
                    newPracticalExam.setContent("");
                    return newPracticalExam;
                });

        return practicalExamMapper.toPracticalExamResponse(practicalExam);
    }

    /**
     * Create new practical exam (User endpoint - requires ownership check).
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous
     * blocking I/O operations. Virtual threads yield during database queries.
     */
    @Override
    @Transactional
    public PracticalExamResponse createPracticalExam(CreatePracticalExamRequest request) {
        // Get current user ID
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();

        // Verify that the exam exists
        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Check exam ownership
        if (!exam.getUploadedBy().equals(currentUserId)) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "You can only create practical exam content for exams that you created"
            );
        }

        // Check exam is not approved
        if (exam.getIsApproved() != null && exam.getIsApproved()) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "Cannot create practical exam content for an approved exam"
            );
        }

        // Check if practical exam already exists for this exam
        if (practicalExamRepository.existsByExamId(request.getExamId())) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "Practical exam already exists for this exam"
            );
        }

        // Blocking I/O - virtual thread yields here
        PracticalExam practicalExam = new PracticalExam();
        practicalExam.setExamId(request.getExamId());
        practicalExam.setContent(request.getContent());

        PracticalExam savedPracticalExam = practicalExamRepository.save(practicalExam);

        return practicalExamMapper.toPracticalExamResponse(savedPracticalExam);
    }
}

