package com.se.hub.application.projectmanagementservice.exammanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.constant.ExamMessageCodeConstant;
import com.se.hub.application.projectmanagementservice.exammanagement.constant.ExamMessageConstant;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.PracticalExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.service.PracticalExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Public Practical Exam Controller
 * Provides public access to practical exam content without authentication
 * Used for displaying practical exam content on public pages
 */
@RestController
@RequestMapping("/api/practical-exams")
@RequiredArgsConstructor
@Tag(name = "Public Practical Exam Access", description = "Public APIs for accessing practical exam content")
public class PracticalExamController {

    private final PracticalExamService practicalExamService;

    @GetMapping("/{examId}")
    @Operation(summary = "Get practical exam by exam ID (Public)", description = "Retrieve practical exam content for a specific exam - No authentication required")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = ExamMessageConstant.PRACTICAL_EXAM_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<PracticalExamResponse>> getPracticalExamByExamId(@PathVariable String examId) {
        PracticalExamResponse data = practicalExamService.getPracticalExamByExamId(examId);

        GenericResponse<PracticalExamResponse> response = GenericResponse.<PracticalExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(ExamMessageCodeConstant.PRACTICAL_EXAM_RETRIEVED)
                        .messageDetail(ExamMessageConstant.PRACTICAL_EXAM_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create practical exam (User)", description = "Create a new practical exam for an exam - Requires authentication, user must own the exam and exam must not be approved")
    @ApiResponses(value = {
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_200, description = "Practical exam created successfully"),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_400, description = "Invalid request body or practical exam already exists"),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_401, description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User does not own this exam or exam is already approved"),
            @ApiResponse(responseCode = ExamMessageCodeConstant.RESPONSE_CODE_404, description = ExamMessageConstant.EXAM_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<PracticalExamResponse>> createPracticalExam(
            @Valid @RequestBody CreatePracticalExamRequest request
    ) {
        PracticalExamResponse data = practicalExamService.createPracticalExam(request);

        GenericResponse<PracticalExamResponse> response = GenericResponse.<PracticalExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("PRACTICAL_EXAM_CREATED")
                        .messageDetail("Practical exam created successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
}

