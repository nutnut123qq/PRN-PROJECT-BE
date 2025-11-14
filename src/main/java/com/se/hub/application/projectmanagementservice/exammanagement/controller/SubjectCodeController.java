package com.se.hub.application.projectmanagementservice.exammanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.CreateSubjectCodeRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.UpdateSubjectCodeRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.SubjectCodeResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.ExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.constant.SubjectCodeMessageCodeConstant;
import com.se.hub.application.projectmanagementservice.exammanagement.constant.SubjectCodeMessageConstant;
import com.se.hub.application.projectmanagementservice.exammanagement.service.SubjectCodeService;
import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.DocumentResponse;
import com.se.hub.application.projectmanagementservice.documentmanagement.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SubjectCode Controller
 * Provides CRUD operations for SubjectCode management
 */
@RestController
@RequestMapping("/api/subject-codes")
@RequiredArgsConstructor
@Validated
@Tag(name = "SubjectCode Management", description = "APIs for managing subject codes")
public class SubjectCodeController {

    private final SubjectCodeService subjectCodeService;
    private final DocumentService documentService;

    @PostMapping
    @Operation(summary = "Create SubjectCode", description = "Create a new SubjectCode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_200, description = SubjectCodeMessageConstant.SUBJECT_CODE_CREATED_SUCCESSFULLY),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_400, description = SubjectCodeMessageConstant.INVALID_REQUEST_BODY)
    })
    public ResponseEntity<GenericResponse<SubjectCodeResponse>> createSubjectCode(
            @Valid @RequestBody CreateSubjectCodeRequest request
    ) {
        SubjectCodeResponse data = subjectCodeService.createSubjectCode(request);

        GenericResponse<SubjectCodeResponse> response = GenericResponse.<SubjectCodeResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(SubjectCodeMessageCodeConstant.SUBJECT_CODE_CREATED)
                        .messageDetail(SubjectCodeMessageConstant.SUBJECT_CODE_CREATED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update SubjectCode", description = "Update an existing SubjectCode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_200, description = SubjectCodeMessageConstant.SUBJECT_CODE_UPDATED_SUCCESSFULLY),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_404, description = SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_400, description = SubjectCodeMessageConstant.INVALID_REQUEST_BODY)
    })
    public ResponseEntity<GenericResponse<SubjectCodeResponse>> updateSubjectCode(
            @PathVariable String id,
            @Valid @RequestBody UpdateSubjectCodeRequest request
    ) {
        SubjectCodeResponse data = subjectCodeService.updateSubjectCode(id, request);

        GenericResponse<SubjectCodeResponse> response = GenericResponse.<SubjectCodeResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(SubjectCodeMessageCodeConstant.SUBJECT_CODE_UPDATED)
                        .messageDetail(SubjectCodeMessageConstant.SUBJECT_CODE_UPDATED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete SubjectCode", description = "Delete a SubjectCode (fails if has associated exams)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_200, description = SubjectCodeMessageConstant.SUBJECT_CODE_DELETED_SUCCESSFULLY),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_404, description = SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_400, description = SubjectCodeMessageConstant.SUBJECT_CODE_CANNOT_BE_DELETED)
    })
    public ResponseEntity<GenericResponse<Void>> deleteSubjectCode(@PathVariable String id) {
        subjectCodeService.deleteSubjectCode(id);

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(SubjectCodeMessageCodeConstant.SUBJECT_CODE_DELETED)
                        .messageDetail(SubjectCodeMessageConstant.SUBJECT_CODE_DELETED_SUCCESSFULLY)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get SubjectCode by ID", description = "Retrieve detailed information of a specific SubjectCode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_200, description = SubjectCodeMessageConstant.SUBJECT_CODE_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_404, description = SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<SubjectCodeResponse>> getSubjectCodeById(@PathVariable String id) {
        SubjectCodeResponse data = subjectCodeService.getSubjectCodeById(id);

        GenericResponse<SubjectCodeResponse> response = GenericResponse.<SubjectCodeResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(SubjectCodeMessageCodeConstant.SUBJECT_CODE_RETRIEVED)
                        .messageDetail(SubjectCodeMessageConstant.SUBJECT_CODE_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get SubjectCodes", description = "Retrieve list of SubjectCodes filtered by semester and/or major")
    @ApiResponses(value = {
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_200, description = SubjectCodeMessageConstant.SUBJECT_CODE_LIST_RETRIEVED_SUCCESSFULLY)
    })
    public ResponseEntity<GenericResponse<List<SubjectCodeResponse>>> getSubjectCodes(
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String major
    ) {
        List<SubjectCodeResponse> data = subjectCodeService.getSubjectCodesBySemesterAndMajor(semester, major);

        GenericResponse<List<SubjectCodeResponse>> response = GenericResponse.<List<SubjectCodeResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(SubjectCodeMessageCodeConstant.SUBJECT_CODE_LIST_RETRIEVED)
                        .messageDetail(SubjectCodeMessageConstant.SUBJECT_CODE_LIST_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/exams")
    @Operation(summary = "Get Exams by SubjectCode", description = "Retrieve all Exams associated with a SubjectCode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_200, description = SubjectCodeMessageConstant.EXAMS_BY_SUBJECT_CODE_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_404, description = SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<List<ExamResponse>>> getExamsBySubjectCodeId(@PathVariable String id) {
        List<ExamResponse> data = subjectCodeService.getExamsBySubjectCodeId(id);

        GenericResponse<List<ExamResponse>> response = GenericResponse.<List<ExamResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(SubjectCodeMessageCodeConstant.EXAMS_BY_SUBJECT_CODE_RETRIEVED)
                        .messageDetail(SubjectCodeMessageConstant.EXAMS_BY_SUBJECT_CODE_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/documents")
    @Operation(summary = "Get Documents by SubjectCode", description = "Retrieve all Documents associated with a SubjectCode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_200, description = "Documents retrieved successfully"),
            @ApiResponse(responseCode = SubjectCodeMessageCodeConstant.RESPONSE_CODE_404, description = SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<List<DocumentResponse>>> getDocumentsBySubjectCodeId(@PathVariable String id) {
        List<DocumentResponse> data = documentService.getDocumentsBySubjectCodeId(id);

        GenericResponse<List<DocumentResponse>> response = GenericResponse.<List<DocumentResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(SubjectCodeMessageCodeConstant.EXAMS_BY_SUBJECT_CODE_RETRIEVED)
                        .messageDetail("Documents retrieved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
}


