package com.se.hub.application.projectmanagementservice.administration.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.administration.constant.AdminConstant;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminExamResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.ExamStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminExamService;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.SubjectCodeMapper;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.SubjectCodeRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.CommentService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminExamServiceImpl implements AdminExamService {

    private final ExamRepository examRepository;
    private final SubjectCodeRepository subjectCodeRepository;
    private final UserRepository userRepository;
    private final CommentService commentService;

    @Override
    public PagingResponse<AdminExamResponse> getAllExams(
            String examType,
            String searchText,
            PagingRequest pagingRequest
    ) {
        log.info("[AdminExamService.getAllExams] Request received - examType: {}, searchText: {}, page: {}, size: {}",
                examType, searchText, pagingRequest.getPage(), pagingRequest.getSize());

        Sort sort = pagingRequest.getSortRequest() != null
                ? PagingUtil.createSort(pagingRequest)
                : Sort.by(Sort.Direction.DESC, "created_date");

        int pageIndex = pagingRequest.getPage() - PAGE_SIZE_INDEX;
        log.info("[AdminExamService.getAllExams] Calculated pageIndex: {} (PAGE_SIZE_INDEX: {})", pageIndex, PAGE_SIZE_INDEX);

        PageRequest pageRequest = PageRequest.of(
                pageIndex,
                pagingRequest.getSize(),
                sort
        );

        log.info("[AdminExamService.getAllExams] Calling examRepository.searchExamsForAdmin with pageIndex: {}, size: {}", 
                pageIndex, pagingRequest.getSize());

        Page<Exam> page = examRepository.searchExamsForAdmin(examType, searchText, pageRequest);
        
        log.info("[AdminExamService.getAllExams] Repository returned - totalElements: {}, totalPages: {}, contentSize: {}",
                page.getTotalElements(), page.getTotalPages(), page.getContent().size());

        List<AdminExamResponse> items = page.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        log.info("[AdminExamService.getAllExams] Mapped to {} AdminExamResponse items", items.size());

        PagingResponse<AdminExamResponse> response = new PagingResponse<>(
                items,
                pagingRequest,
                page.getTotalElements()
        );

        log.info("[AdminExamService.getAllExams] Returning PagingResponse with {} items, totalElements: {}",
                response.getContent().size(), page.getTotalElements());

        return response;
    }

    @Override
    public AdminExamResponse getExamById(String id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.EXAM_NOT_FOUND
                ));

        return mapToResponse(exam);
    }

    @Override
    @Transactional
    public AdminExamResponse createExam(CreateExamRequest request) {
        log.info("Creating exam with request: {}", request);
        log.info("Semester: {}, Major: {}", request.getSemester(), request.getMajor());
        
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
        // Admin creates exam - automatically approved
        exam.setIsApproved(true);

        log.info("Exam entity before save - Semester: {}, Major: {}", exam.getSemester(), exam.getMajor());
        
        Exam savedExam = examRepository.save(exam);
        
        log.info("Exam entity after save - Semester: {}, Major: {}", savedExam.getSemester(), savedExam.getMajor());
        
        return mapToResponse(savedExam);
    }

    @Override
    @Transactional
    public AdminExamResponse updateExam(String id, UpdateExamRequest request) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.EXAM_NOT_FOUND
                ));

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

        exam.setExamType(request.getExamType());
        exam.setExamName(request.getExamName());
        exam.setSubjectCode(subjectCode);
        exam.setDescript(request.getDescript());
        exam.setSemester(request.getSemester());
        exam.setMajor(request.getMajor());

        log.info("Updating exam {} - Semester: {}, Major: {}", id, request.getSemester(), request.getMajor());
        
        Exam updatedExam = examRepository.save(exam);
        return mapToResponse(updatedExam);
    }

    @Override
    @Transactional
    public void deleteExam(String id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.EXAM_NOT_FOUND
                ));

        // Determine target type based on exam type
        String targetType = "PRACTICAL_EXAM".equals(exam.getExamType()) ? "PRACTICAL_EXAM" : "EXAM";
        
        // Delete all comments associated with this exam
        commentService.deleteAllByTarget(targetType, id);

        examRepository.delete(exam);
    }

    @Override
    public ExamStatsResponse getExamStats() {
        long totalExams = examRepository.count();
        long totalFinalExams = examRepository.countByExamType("FINAL");
        long totalPracticalExams = examRepository.countByExamType("PRACTICAL");

        // Count exams created in last 7 days
        LocalDateTime last7Days = LocalDate.now().minusDays(7).atStartOfDay();
        long examsCreatedLast7Days = examRepository.countByCreatedDateAfter(last7Days);

        // Count exams created this month
        LocalDateTime monthStart = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
        long examsCreatedThisMonth = examRepository.countByCreatedDateAfter(monthStart);

        // Get 5 most recent exams
        List<AdminExamResponse> recentExams = examRepository.findTop5ByOrderByCreatedDateDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ExamStatsResponse.builder()
                .totalExams(totalExams)
                .totalFinalExams(totalFinalExams)
                .totalPracticalExams(totalPracticalExams)
                .examsCreatedLast7Days(examsCreatedLast7Days)
                .examsCreatedThisMonth(examsCreatedThisMonth)
                .recentExams(recentExams)
                .build();
    }

    /**
     * Map Exam entity to AdminExamResponse (includes uploader info)
     */
    private AdminExamResponse mapToResponse(Exam exam) {
        // Get uploader info if available
        String uploaderName = null;
        String uploaderEmail = null;
        if (exam.getUploadedBy() != null) {
            User uploader = userRepository.findById(exam.getUploadedBy()).orElse(null);
            if (uploader != null) {
                // Get email from profile if available
                if (uploader.getProfile() != null && uploader.getProfile().getEmail() != null) {
                    uploaderEmail = uploader.getProfile().getEmail();
                }

                if (uploader.getProfile() != null) {
                    uploaderName = uploader.getProfile().getFullName();
                } else {
                    uploaderName = uploader.getId(); // Fallback to user ID
                }
            }
        }

        String subjectCodeValue = exam.getSubjectCode() != null ? exam.getSubjectCode().getCode() : null;
        
        return AdminExamResponse.builder()
                .id(exam.getId())
                .examType(exam.getExamType())
                .examName(exam.getExamName())
                .subjectCode(subjectCodeValue)
                .uploadedBy(exam.getUploadedBy())
                .uploaderName(uploaderName)
                .uploaderEmail(uploaderEmail)
                .descript(exam.getDescript())
                .semester(exam.getSemester())
                .major(exam.getMajor())
                .isApproved(exam.getIsApproved())
                .createdDate(exam.getCreatedDate())
                .modifiedDate(exam.getUpdatedDate())
                .build();
    }
    
    @Override
    @Transactional
    public AdminExamResponse approveExam(String id) {
        log.info("Approving exam with id: {}", id);
        
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.EXAM_NOT_FOUND
                ));
        
        // Toggle approval status
        exam.setIsApproved(!exam.getIsApproved());
        
        log.info("Toggled exam approval status from {} to {}", !exam.getIsApproved(), exam.getIsApproved());
        
        Exam updatedExam = examRepository.save(exam);
        return mapToResponse(updatedExam);
    }
}
