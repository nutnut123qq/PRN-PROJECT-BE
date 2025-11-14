package com.se.hub.application.projectmanagementservice.exammanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.ExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.ExamMapper;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.SubjectCodeRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.service.ExamService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private static final int MAX_PAGE_SIZE = 1000;

    private final ExamRepository examRepository;
    private final SubjectCodeRepository subjectCodeRepository;
    private final UserRepository userRepository;
    private final UserStatsService userStatsService;
    private final ExamMapper examMapper;

    /**
     * Get all exams with pagination and filtering.
     * 
     * Virtual Thread Best Practice: This method uses synchronous blocking I/O (JPA repository).
     * The virtual thread automatically yields when waiting for database response, allowing
     * thousands of concurrent requests without blocking platform threads.
     * 
     * Note: We use synchronous code instead of async/CompletableFuture - this is the
     * recommended approach with virtual threads as they handle concurrency automatically.
     */
    @Override
    public PagingResponse<ExamResponse> getAllExams(
            String examType,
            String searchText,
            PagingRequest pagingRequest
    ) {
        log.info("[ExamService.getAllExams] Request - examType: {}, searchText: {}, page: {}, size: {}",
                examType, searchText, pagingRequest.getPage(), pagingRequest.getSize());

        Sort sort = pagingRequest.getSortRequest() != null
                ? PagingUtil.createSort(pagingRequest)
                : Sort.by(Sort.Direction.DESC, "created_date");

        int validatedSize = Math.min(pagingRequest.getSize(), MAX_PAGE_SIZE);
        int pageIndex = pagingRequest.getPage() - PAGE_SIZE_INDEX;
        PageRequest pageRequest = PageRequest.of(
                pageIndex,
                validatedSize,
                sort
        );

        log.info("[ExamService.getAllExams] Calling searchExams with pageIndex: {}, size: {}", pageIndex, validatedSize);

        // Blocking I/O operation - virtual thread yields here during database query
        Page<Exam> page = examRepository.searchExams(examType, searchText, pageRequest);
        
        log.info("[ExamService.getAllExams] Repository returned - totalElements: {}, totalPages: {}, contentSize: {}",
                page.getTotalElements(), page.getTotalPages(), page.getContent().size());

        List<ExamResponse> items = examMapper.toListExamResponse(page.getContent());

        log.info("[ExamService.getAllExams] Mapped to {} ExamResponse items", items.size());

        return new PagingResponse<>(
                items,
                pagingRequest,
                page.getTotalElements()
        );
    }

    /**
     * Get exam by ID.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    public ExamResponse getExamById(String id) {
        // Blocking I/O - virtual thread yields here
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));
        
        // Only return approved exams for public access
        if (!exam.getIsApproved()) {
            throw new AppException(
                    MessageCodeConstant.M003_NOT_FOUND,
                    "Exam not found"
            );
        }

        return examMapper.toExamResponse(exam);
    }

    /**
     * Submit exam and update user statistics.
     * 
     * Virtual Thread Best Practice: This method uses @Transactional with synchronous
     * blocking I/O operations. Virtual threads work seamlessly with Spring transactions.
     * Each database operation causes the virtual thread to yield, allowing high concurrency.
     * 
     * Note: We use synchronous code within transaction - virtual threads handle
     * concurrency automatically without needing async/await patterns.
     */
    @Override
    @Transactional
    public void submitExam(String examId, String userId, int score) {
        // Blocking I/O - virtual thread yields during each database query
        // Verify exam exists
        examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));
        
        // Blocking I/O - virtual thread yields here
        // Verify user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "User not found"
                ));
        
        // Increment only examsDone, no points added
        userStatsService.incrementExamsDoneOnly(userId);
    }

    /**
     * Get related practical exams by matching major or semester.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O with multiple database queries.
     * Virtual threads yield during each blocking operation, enabling high concurrency.
     */
    @Override
    public List<ExamResponse> getRelatedPracticalExams(String examId, int limit) {
        // Blocking I/O - virtual thread yields here
        Exam base = examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Resolve pageable for limiting results and ordering by newest
        PageRequest pr = PageRequest.of(
                0,
                Math.max(1, limit),
                Sort.by(Sort.Direction.DESC, "createdDate")
        );

        String major = base.getMajor();
        String semester = base.getSemester();

        // Blocking I/O - virtual thread yields here
        Page<Exam> page = examRepository.findRelatedPracticalExams(base.getId(), major, semester, pr);
        return examMapper.toListExamResponse(page.getContent());
    }

    /**
     * Get related final exams by matching major or semester.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O with multiple database queries.
     * Virtual threads yield during each blocking operation, enabling high concurrency.
     */
    @Override
    public List<ExamResponse> getRelatedFinalExams(String examId, int limit) {
        // Blocking I/O - virtual thread yields here
        Exam base = examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Exam not found"
                ));

        // Resolve pageable for limiting results and ordering by newest
        PageRequest pr = PageRequest.of(
                0,
                Math.max(1, limit),
                Sort.by(Sort.Direction.DESC, "createdDate")
        );

        String major = base.getMajor();
        String semester = base.getSemester();

        // Blocking I/O - virtual thread yields here
        Page<Exam> page = examRepository.findRelatedFinalExams(base.getId(), major, semester, pr);
        return examMapper.toListExamResponse(page.getContent());
    }
    
    @Override
    @Transactional
    public ExamResponse createExam(com.se.hub.application.projectmanagementservice.administration.dto.request.CreateExamRequest request) {
        // Get or create SubjectCode
        SubjectCode subjectCode = subjectCodeRepository.findByCode(request.getSubjectCode())
                .orElseGet(() -> {
                    // Create new SubjectCode if not exists
                    SubjectCode newSubjectCode = new SubjectCode();
                    newSubjectCode.setCode(request.getSubjectCode());
                    newSubjectCode.setSemester(request.getSemester() != null ? request.getSemester() : "0");
                    newSubjectCode.setMajor(request.getMajor() != null ? request.getMajor() : "PRN232");
                    return subjectCodeRepository.save(newSubjectCode);
                });

        // Get current user ID from SecurityContext
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "User not found"
                ));

        Exam exam = new Exam();
        exam.setExamType(request.getExamType());
        exam.setExamName(request.getExamName());
        exam.setSubjectCode(subjectCode);
        exam.setUploadedBy(user.getId());
        exam.setDescript(request.getDescript());
        exam.setSemester(request.getSemester());
        exam.setMajor(request.getMajor());
        // User creates exam - pending approval
        exam.setIsApproved(false);

        Exam savedExam = examRepository.save(exam);
        return examMapper.toExamResponse(savedExam);
    }
}

