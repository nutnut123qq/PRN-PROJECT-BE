package com.se.hub.application.projectmanagementservice.exammanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.SubmitExamRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.ExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.QuestionResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.constant.ExamMessageCodeConstant;
import com.se.hub.application.projectmanagementservice.exammanagement.constant.ExamMessageConstant;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.SaveQuestionsRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.service.ExamQuestionService;
import com.se.hub.application.projectmanagementservice.exammanagement.service.ExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public Exam Controller
 * Provides public access to exam data without authentication
 * Used for displaying exam lists on public pages like /subjects/final-exam
 */
@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
@Validated
@Tag(name = "Public Exam Access", description = "Public APIs for accessing exam information")
public class ExamController {

    private final ExamService examService;
    private final ExamQuestionService examQuestionService;
    private final ExamRepository examRepository;

    @GetMapping
    @Operation(summary = "Get all exams (Public)", description = "Retrieve paginated list of exams with optional filtering - No authentication required")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.EXAMS_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_400, description = ExamMessageConstant.INVALID_REQUEST_PARAMETERS)
    })
    public ResponseEntity<GenericResponse<PagingResponse<ExamResponse>>> getAllExams(
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) String searchText,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be at least 1") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1") @Max(value = 1000, message = "Size cannot exceed 1000") int size,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        SortRequest sortRequest = SortRequest.builder()
                .field(sortBy)
                .direction(direction)
                .build();

        PagingRequest pagingRequest = new PagingRequest(page, size, sortRequest);

        PagingResponse<ExamResponse> data = examService.getAllExams(
                examType,
                searchText,
                pagingRequest
        );

        GenericResponse<PagingResponse<ExamResponse>> response = GenericResponse.<PagingResponse<ExamResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.EXAM_LIST_RETRIEVED)
                        .messageDetail(ExamMessageConstant.EXAMS_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get exam by ID (Public)", description = "Retrieve detailed information of a specific exam - No authentication required")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.EXAM_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<ExamResponse>> getExamById(@PathVariable String id) {
        ExamResponse data = examService.getExamById(id);

        GenericResponse<ExamResponse> response = GenericResponse.<ExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.EXAM_RETRIEVED)
                        .messageDetail(ExamMessageConstant.EXAM_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/questions")
    @Operation(summary = "Get exam questions (Public)", description = "Retrieve all questions for a specific exam - No authentication required")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.QUESTIONS_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<List<QuestionResponse>>> getExamQuestions(@PathVariable String id) {
        List<QuestionResponse> data = examQuestionService.getQuestions(id);

        GenericResponse<List<QuestionResponse>> response = GenericResponse.<List<QuestionResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.EXAM_QUESTIONS_RETRIEVED)
                        .messageDetail(ExamMessageConstant.QUESTIONS_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/related-practical")
    @Operation(summary = "Get related practical exams (Public)", description = "Retrieve related practical exams by major or semester - No authentication required")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.RELATED_EXAMS_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<List<ExamResponse>>> getRelatedPracticalExams(
            @PathVariable String id,
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "Limit must be at least 1") @Max(value = 100, message = "Limit cannot exceed 100") int limit
    ) {
        List<ExamResponse> data = examService.getRelatedPracticalExams(id, limit);

        GenericResponse<List<ExamResponse>> response = GenericResponse.<List<ExamResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.RELATED_PRACTICAL_EXAMS_RETRIEVED)
                        .messageDetail(ExamMessageConstant.RELATED_EXAMS_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/related-final")
    @Operation(summary = "Get related final exams (Public)", description = "Retrieve related final exams by major or semester - No authentication required")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.RELATED_EXAMS_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<List<ExamResponse>>> getRelatedFinalExams(
            @PathVariable String id,
            @RequestParam(defaultValue = "5") @Min(value = 1, message = "Limit must be at least 1") @Max(value = 100, message = "Limit cannot exceed 100") int limit
    ) {
        List<ExamResponse> data = examService.getRelatedFinalExams(id, limit);

        GenericResponse<List<ExamResponse>> response = GenericResponse.<List<ExamResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.RELATED_FINAL_EXAMS_RETRIEVED)
                        .messageDetail(ExamMessageConstant.RELATED_EXAMS_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{examId}/submit")
    @Operation(summary = "Submit exam (Public)", description = "Submit exam and increment user stats - No authentication required")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.EXAM_SUBMITTED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_OR_USER_NOT_FOUND),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_400, description = ExamMessageConstant.INVALID_REQUEST_BODY)
    })
    public ResponseEntity<GenericResponse<Void>> submitExam(
            @PathVariable String examId,
            @Valid @RequestBody SubmitExamRequest request
    ) {
        examService.submitExam(examId, request.getUserId(), request.getScore());
        
        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.EXAM_SUBMITTED)
                        .messageDetail(ExamMessageConstant.EXAM_SUBMITTED_SUCCESSFULLY)
                        .build())
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    @Operation(summary = "Create new exam (User)", description = "Create a new exam (Final or Practical) - Requires authentication, exam will be pending approval")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.EXAM_CREATED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_400, description = ExamMessageConstant.INVALID_REQUEST_BODY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_401, description = "Unauthorized - Authentication required")
    })
    public ResponseEntity<GenericResponse<ExamResponse>> createExam(
            @Valid @RequestBody com.se.hub.application.projectmanagementservice.administration.dto.request.CreateExamRequest request
    ) {
        ExamResponse data = examService.createExam(request);

        GenericResponse<ExamResponse> response = GenericResponse.<ExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.EXAM_CREATED)
                        .messageDetail("Exam created successfully and pending approval")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{examId}/questions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Save exam questions (User)", description = "Save or update questions for a specific exam - Requires authentication, user must own the exam and exam must not be approved")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = "Questions saved successfully"),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_400, description = "Invalid request body"),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_401, description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User does not own this exam or exam is already approved"),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<Void>> saveExamQuestions(
            @PathVariable String examId,
            @Valid @RequestBody SaveQuestionsRequest request
    ) {
        // Get current user ID
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();

        // Verify exam exists
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        ExamMessageConstant.EXAM_NOT_FOUND
                ));

        // Check exam ownership
        if (!exam.getUploadedBy().equals(currentUserId)) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "You can only save questions for exams that you created"
            );
        }

        // Check exam is not approved
        if (exam.getIsApproved() != null && exam.getIsApproved()) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "Cannot modify questions for an approved exam"
            );
        }

        // Save questions
        examQuestionService.saveQuestions(examId, request);

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.EXAM_QUESTIONS_RETRIEVED)
                        .messageDetail("Questions saved successfully")
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}

