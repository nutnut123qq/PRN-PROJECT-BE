package com.se.hub.application.projectmanagementservice.administration.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.constant.AdminConstant;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminExamResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.ExamStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminExamService;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.SaveQuestionsRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.QuestionResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.service.ExamQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/exams")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Exam Management", description = "APIs for managing exams (Final & Practical) - Admin only")
public class AdminExamController {

    private final AdminExamService adminExamService;
    private final ExamQuestionService examQuestionService;

    @GetMapping
    @Operation(summary = "Get all exams", description = "Retrieve paginated list of exams with optional filtering by type and search")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<PagingResponse<AdminExamResponse>>> getAllExams(
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) String searchText,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        SortRequest sortRequest = SortRequest.builder()
                .field(sortBy)
                .direction(direction)
                .build();

        PagingRequest pagingRequest = new PagingRequest(page, size, sortRequest);

        PagingResponse<AdminExamResponse> data = adminExamService.getAllExams(
                examType,
                searchText,
                pagingRequest
        );

        GenericResponse<PagingResponse<AdminExamResponse>> response = GenericResponse.<PagingResponse<AdminExamResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_LIST_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.EXAM_LIST_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get exam by ID", description = "Retrieve detailed information of a specific exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminExamResponse>> getExamById(@PathVariable String id) {
        AdminExamResponse data = adminExamService.getExamById(id);

        GenericResponse<AdminExamResponse> response = GenericResponse.<AdminExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.EXAM_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create new exam", description = "Create a new exam (Final or Practical)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or subject code already exists"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminExamResponse>> createExam(
            @Valid @RequestBody CreateExamRequest request
    ) {
        AdminExamResponse data = adminExamService.createExam(request);

        GenericResponse<AdminExamResponse> response = GenericResponse.<AdminExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_CREATED_CODE)
                        .messageDetail(AdminConstant.EXAM_CREATED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update exam", description = "Update existing exam information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or subject code already exists"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminExamResponse>> updateExam(
            @PathVariable String id,
            @Valid @RequestBody UpdateExamRequest request
    ) {
        AdminExamResponse data = adminExamService.updateExam(id, request);

        GenericResponse<AdminExamResponse> response = GenericResponse.<AdminExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_UPDATED_CODE)
                        .messageDetail(AdminConstant.EXAM_UPDATED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete exam", description = "Delete an exam by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<Void>> deleteExam(@PathVariable String id) {
        adminExamService.deleteExam(id);

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_DELETED_CODE)
                        .messageDetail(AdminConstant.EXAM_DELETED_SUCCESS)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get exam statistics", description = "Retrieve comprehensive statistics about exams")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<ExamStatsResponse>> getExamStats() {
        ExamStatsResponse data = adminExamService.getExamStats();

        GenericResponse<ExamStatsResponse> response = GenericResponse.<ExamStatsResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_STATS_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.EXAM_STATS_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "Approve/Unapprove exam", description = "Toggle the approval status of an exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam approval status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminExamResponse>> approveExam(@PathVariable String id) {
        AdminExamResponse data = adminExamService.approveExam(id);

        GenericResponse<AdminExamResponse> response = GenericResponse.<AdminExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_UPDATED_CODE)
                        .messageDetail("Exam approval status updated successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/questions")
    @Operation(summary = "Get exam questions", description = "Retrieve all questions for a specific exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Questions retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<List<QuestionResponse>>> getExamQuestions(@PathVariable String id) {
        List<QuestionResponse> data = examQuestionService.getQuestions(id);

        GenericResponse<List<QuestionResponse>> response = GenericResponse.<List<QuestionResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_QUESTIONS_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.EXAM_QUESTIONS_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/questions")
    @Operation(summary = "Save exam questions", description = "Save or update questions for a specific exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Questions saved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<Void>> saveExamQuestions(
            @PathVariable String id,
            @Valid @RequestBody SaveQuestionsRequest request
    ) {
        examQuestionService.saveQuestions(id, request);

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.EXAM_QUESTIONS_SAVED_CODE)
                        .messageDetail(AdminConstant.EXAM_QUESTIONS_SAVED_SUCCESS)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}
