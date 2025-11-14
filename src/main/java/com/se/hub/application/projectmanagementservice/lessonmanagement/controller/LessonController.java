package com.se.hub.application.projectmanagementservice.lessonmanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Document;
import com.se.hub.application.projectmanagementservice.documentmanagement.repository.DocumentRepository;
import com.se.hub.application.projectmanagementservice.lessonmanagement.constant.LessonMessageCodes;
import com.se.hub.application.projectmanagementservice.lessonmanagement.constant.LessonMessageConstants;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request.CreateLessonRequest;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.response.LessonResponse;
import com.se.hub.application.projectmanagementservice.lessonmanagement.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
@Tag(name = "Lesson Management", description = "Public APIs for accessing lessons")
public class LessonController {

    private final LessonService lessonService;
    private final DocumentRepository documentRepository;

    @GetMapping("/document/{documentId}")
    @Operation(summary = "Get lessons by document ID", description = "Retrieve all lessons for a specific document (Public)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lessons retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<GenericResponse<List<LessonResponse>>> getLessonsByDocumentId(
            @PathVariable String documentId
    ) {
        List<LessonResponse> data = lessonService.getLessonsByDocumentId(documentId);

        GenericResponse<List<LessonResponse>> response = GenericResponse.<List<LessonResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(LessonMessageCodes.LESSON_LIST_SUCCESS)
                        .messageDetail(LessonMessageConstants.API_LESSON_LIST_RETRIEVED)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get lesson by ID", description = "Retrieve detailed information of a specific lesson (Public)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lesson retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Lesson not found")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<GenericResponse<LessonResponse>> getLessonById(@PathVariable String id) {
        LessonResponse data = lessonService.getLessonById(id);

        GenericResponse<LessonResponse> response = GenericResponse.<LessonResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(LessonMessageCodes.LESSON_GET_SUCCESS)
                        .messageDetail(LessonMessageConstants.API_LESSON_RETRIEVED)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create lesson (User)", description = "Create a new lesson for a document - Requires authentication, user must own the document and document must not be approved")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lesson created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User does not own this document or document is already approved"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<GenericResponse<LessonResponse>> createLesson(
            @Valid @RequestBody CreateLessonRequest request
    ) {
        // Get current user ID
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();

        // Verify document exists
        Document document = documentRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        LessonMessageConstants.DOCUMENT_NOT_FOUND_MESSAGE
                ));

        // Check document ownership
        if (!document.getUploadedBy().equals(currentUserId)) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "You can only create lessons for documents that you created"
            );
        }

        // Check document is not approved
        if (document.getIsApproved() != null && document.getIsApproved()) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "Cannot create lessons for an approved document"
            );
        }

        LessonResponse data = lessonService.createLesson(request);

        GenericResponse<LessonResponse> response = GenericResponse.<LessonResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(LessonMessageCodes.LESSON_CREATE_SUCCESS)
                        .messageDetail(LessonMessageConstants.API_LESSON_CREATED)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
}
