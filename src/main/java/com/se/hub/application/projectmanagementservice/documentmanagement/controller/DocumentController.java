package com.se.hub.application.projectmanagementservice.documentmanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.documentmanagement.constant.DocumentMessageCodes;
import com.se.hub.application.projectmanagementservice.documentmanagement.constant.DocumentMessageConstants;
import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.DocumentResponse;
import com.se.hub.application.projectmanagementservice.documentmanagement.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import lombok.extern.slf4j.Slf4j;

/**
 * Document Controller.
 * 
 * Virtual Thread Best Practice: All endpoints run on virtual threads automatically
 * via Spring Boot global configuration. Methods return ResponseEntity directly
 * instead of CompletableFuture, making the code simpler and more performant.
 */
@RestController
@Slf4j
@RequestMapping("/api/documents")
@Tag(name = "Document Management", description = "APIs for managing documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * Get documents by course ID with pagination.
     * Virtual Thread: Automatically runs on virtual thread - yields during database query.
     */
    @GetMapping("/course/{courseId}")
    @Operation(summary = "Get documents by course", description = "Retrieve a paginated list of documents for a specific course")
    @ApiResponses(value = {
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_OK, description = DocumentMessageConstants.API_DOCUMENTS_RETRIEVED),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_BAD_REQUEST, description = DocumentMessageConstants.API_INVALID_COURSE_ID),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_NOT_FOUND, description = DocumentMessageConstants.API_COURSE_NOT_FOUND),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = DocumentMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<Page<DocumentResponse>>> getDocumentsByCourse(
            @PathVariable String courseId,
            Pageable pageable) {
        Page<DocumentResponse> data = documentService.getDocumentsByCourseId(courseId, pageable);
        return ResponseEntity.ok(buildSuccessResponse(data));
    }

    /**
     * Get document details by ID.
     * Virtual Thread: Automatically runs on virtual thread - yields during database query.
     */
    @GetMapping("/{documentId}")
    @Operation(summary = "Get document details", description = "Retrieve detailed information of a specific document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_OK, description = DocumentMessageConstants.API_DOCUMENT_DETAILS_RETRIEVED),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_BAD_REQUEST, description = DocumentMessageConstants.API_INVALID_DOCUMENT_ID),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_NOT_FOUND, description = DocumentMessageConstants.API_DOCUMENT_NOT_FOUND),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = DocumentMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<DocumentResponse>> getDocumentDetails(@PathVariable String documentId) {
        DocumentResponse data = documentService.getDocumentDetails(documentId);
        return ResponseEntity.ok(buildSuccessResponse(data));
    }

    /**
     * Get suggested documents for a specific document.
     * Virtual Thread: Automatically runs on virtual thread - yields during database queries.
     */
    @GetMapping("/{documentId}/suggestions")
    @Operation(summary = "Get suggested documents", description = "Retrieve a list of suggested documents related to the specified document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_OK, description = DocumentMessageConstants.API_SUGGESTED_DOCUMENTS_RETRIEVED),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_BAD_REQUEST, description = DocumentMessageConstants.API_INVALID_DOCUMENT_ID),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_NOT_FOUND, description = DocumentMessageConstants.API_DOCUMENT_NOT_FOUND),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = DocumentMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<List<DocumentResponse>>> getSuggestedDocuments(@PathVariable String documentId) {
        List<DocumentResponse> data = documentService.getSuggestedDocuments(documentId);
        return ResponseEntity.ok(buildSuccessResponse(data));
    }

    /**
     * Get 4 latest documents by created date.
     * Virtual Thread: Automatically runs on virtual thread - yields during database query.
     */
    @GetMapping("/latest")
    @Operation(summary = "Get latest documents", description = "Retrieve the 4 most recent documents by creation date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_OK, description = DocumentMessageConstants.API_LATEST_DOCUMENTS_RETRIEVED),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = DocumentMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<List<DocumentResponse>>> getLatestDocuments() {
        List<DocumentResponse> data = documentService.getLatestDocuments();
        return ResponseEntity.ok(buildSuccessResponse(data));
    }

    /**
     * Get all documents with pagination (public endpoint).
     * Virtual Thread: Automatically runs on virtual thread - yields during database query.
     */
    @GetMapping
    @Operation(summary = "Get all documents", description = "Retrieve paginated list of all documents")
    @ApiResponses(value = {
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_OK, description = DocumentMessageConstants.API_DOCUMENTS_RETRIEVED),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = DocumentMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public ResponseEntity<GenericResponse<Page<DocumentResponse>>> getAllDocuments(Pageable pageable) {
        Page<DocumentResponse> data = documentService.getAllDocuments(pageable);
        return ResponseEntity.ok(buildSuccessResponse(data));
    }

    /**
     * Create new document (User endpoint - requires authentication, document will be pending approval).
     * Virtual Thread: Automatically runs on virtual thread - yields during database query.
     */
    @PostMapping
    @Operation(summary = "Create new document (User)", description = "Create a new document - Requires authentication, document will be pending approval")
    @ApiResponses(value = {
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_OK, description = "Document created successfully and pending approval"),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_BAD_REQUEST, description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required")
    })
    public ResponseEntity<GenericResponse<DocumentResponse>> createDocument(
            @org.springframework.web.bind.annotation.RequestBody @jakarta.validation.Valid com.se.hub.application.projectmanagementservice.administration.dto.request.CreateDocumentRequest request
    ) {
        DocumentResponse data = documentService.createDocument(request);

        GenericResponse<DocumentResponse> response = GenericResponse.<DocumentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_CREATED")
                        .messageDetail("Document created successfully and pending approval")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    private <T> GenericResponse<T> buildSuccessResponse(T data) {
        return GenericResponse.<T>builder()
                .isSuccess(true)
                .message(new MessageDTO(DocumentMessageCodes.SUCCESS, DocumentMessageConstants.MESSAGE_GET_DATA_SUCCESS))
                .data(data)
                .build();
    }
}
