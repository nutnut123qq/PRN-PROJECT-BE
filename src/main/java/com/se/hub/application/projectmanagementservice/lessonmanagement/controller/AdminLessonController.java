package com.se.hub.application.projectmanagementservice.lessonmanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.lessonmanagement.constant.LessonMessageCodes;
import com.se.hub.application.projectmanagementservice.lessonmanagement.constant.LessonMessageConstants;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request.CreateLessonRequest;
import com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request.UpdateLessonRequest;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/lessons")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Lesson Management", description = "APIs for managing lessons - Admin only")
public class AdminLessonController {

    private final LessonService lessonService;

    @GetMapping("/document/{documentId}")
    @Operation(summary = "Get lessons by document ID", description = "Retrieve all lessons for a specific document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lessons retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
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
    @Operation(summary = "Get lesson by ID", description = "Retrieve detailed information of a specific lesson")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lesson retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Lesson not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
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
    @Operation(summary = "Create new lesson", description = "Create a new lesson for a document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lesson created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<LessonResponse>> createLesson(
            @Valid @RequestBody CreateLessonRequest request
    ) {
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

    @PutMapping("/{id}")
    @Operation(summary = "Update lesson", description = "Update existing lesson information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lesson updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Lesson not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<LessonResponse>> updateLesson(
            @PathVariable String id,
            @Valid @RequestBody UpdateLessonRequest request
    ) {
        LessonResponse data = lessonService.updateLesson(id, request);

        GenericResponse<LessonResponse> response = GenericResponse.<LessonResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(LessonMessageCodes.LESSON_UPDATE_SUCCESS)
                        .messageDetail(LessonMessageConstants.API_LESSON_UPDATED)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete lesson", description = "Delete a lesson by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lesson deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Lesson not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<Void>> deleteLesson(@PathVariable String id) {
        lessonService.deleteLesson(id);

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(LessonMessageCodes.LESSON_DELETE_SUCCESS)
                        .messageDetail(LessonMessageConstants.API_LESSON_DELETED)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}
