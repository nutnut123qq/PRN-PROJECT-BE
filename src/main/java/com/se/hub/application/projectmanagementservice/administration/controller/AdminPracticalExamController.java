package com.se.hub.application.projectmanagementservice.administration.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdatePracticalExamRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.PracticalExamResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminPracticalExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/practical-exams")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Practical Exam Management", description = "APIs for managing practical exam content - Admin only")
public class AdminPracticalExamController {

    private final AdminPracticalExamService adminPracticalExamService;

    @GetMapping("/{examId}")
    @Operation(summary = "Get practical exam by exam ID", description = "Retrieve practical exam content for a specific exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Practical exam retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<PracticalExamResponse>> getPracticalExamByExamId(@PathVariable String examId) {
        PracticalExamResponse data = adminPracticalExamService.getPracticalExamByExamId(examId);

        GenericResponse<PracticalExamResponse> response = GenericResponse.<PracticalExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("PRACTICAL_EXAM_RETRIEVED")
                        .messageDetail("Practical exam retrieved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create new practical exam", description = "Create a new practical exam for an exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Practical exam created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or practical exam already exists"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<PracticalExamResponse>> createPracticalExam(
            @Valid @RequestBody CreatePracticalExamRequest request
    ) {
        PracticalExamResponse data = adminPracticalExamService.createPracticalExam(request);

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

    @PutMapping("/{examId}")
    @Operation(summary = "Update practical exam", description = "Update existing practical exam content")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Practical exam updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<PracticalExamResponse>> updatePracticalExam(
            @PathVariable String examId,
            @Valid @RequestBody UpdatePracticalExamRequest request
    ) {
        PracticalExamResponse data = adminPracticalExamService.updatePracticalExam(examId, request);

        GenericResponse<PracticalExamResponse> response = GenericResponse.<PracticalExamResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("PRACTICAL_EXAM_UPDATED")
                        .messageDetail("Practical exam updated successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{examId}")
    @Operation(summary = "Delete practical exam", description = "Delete a practical exam by exam ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Practical exam deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Practical exam not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<Void>> deletePracticalExam(@PathVariable String examId) {
        adminPracticalExamService.deletePracticalExam(examId);

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("PRACTICAL_EXAM_DELETED")
                        .messageDetail("Practical exam deleted successfully")
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}
