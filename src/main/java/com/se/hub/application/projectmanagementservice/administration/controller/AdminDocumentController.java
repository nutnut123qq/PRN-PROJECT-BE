package com.se.hub.application.projectmanagementservice.administration.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateDocumentRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateDocumentRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminDocumentResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.DocumentStatsResponse;
import com.se.hub.application.common.service.FileStorageService;
import com.se.hub.application.projectmanagementservice.administration.service.AdminDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/admin/documents")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Document Management", description = "APIs for managing documents - Admin only")
public class AdminDocumentController {

    private final AdminDocumentService adminDocumentService;
    private final FileStorageService fileStorageService;

    @GetMapping
    @Operation(summary = "Get all documents", description = "Retrieve paginated list of documents with optional search")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documents retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<PagingResponse<AdminDocumentResponse>>> getAllDocuments(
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

        PagingResponse<AdminDocumentResponse> data = adminDocumentService.getAllDocuments(
                searchText,
                pagingRequest
        );

        GenericResponse<PagingResponse<AdminDocumentResponse>> response = GenericResponse.<PagingResponse<AdminDocumentResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_LIST_SUCCESS")
                        .messageDetail("Documents retrieved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get document by ID", description = "Retrieve detailed information of a specific document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminDocumentResponse>> getDocumentById(@PathVariable String id) {
        AdminDocumentResponse data = adminDocumentService.getDocumentById(id);

        GenericResponse<AdminDocumentResponse> response = GenericResponse.<AdminDocumentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_GET_SUCCESS")
                        .messageDetail("Document retrieved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    @Operation(summary = "Upload document file", description = "Upload PDF, DOCX, TXT, or PPTX file for a document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<String>> uploadFile(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            String filePath = fileStorageService.storeFile(file);
            String fileType = file.getOriginalFilename()
                    .substring(file.getOriginalFilename().lastIndexOf(".") + 1);
            
            GenericResponse<String> response = GenericResponse.<String>builder()
                    .isSuccess(true)
                    .message(MessageDTO.builder()
                            .messageCode("FILE_UPLOAD_SUCCESS")
                            .messageDetail("File uploaded successfully")
                            .build())
                    .data(filePath)
                    .build();
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            GenericResponse<String> response = GenericResponse.<String>builder()
                    .isSuccess(false)
                    .message(MessageDTO.builder()
                            .messageCode("FILE_UPLOAD_ERROR")
                            .messageDetail("Failed to upload file: " + e.getMessage())
                            .build())
                    .build();
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping
    @Operation(summary = "Create new document", description = "Create a new document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminDocumentResponse>> createDocument(
            @Valid @RequestBody CreateDocumentRequest request
    ) {
        AdminDocumentResponse data = adminDocumentService.createDocument(request);

        GenericResponse<AdminDocumentResponse> response = GenericResponse.<AdminDocumentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_CREATE_SUCCESS")
                        .messageDetail("Document created successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update document", description = "Update existing document information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminDocumentResponse>> updateDocument(
            @PathVariable String id,
            @Valid @RequestBody UpdateDocumentRequest request
    ) {
        AdminDocumentResponse data = adminDocumentService.updateDocument(id, request);

        GenericResponse<AdminDocumentResponse> response = GenericResponse.<AdminDocumentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_UPDATE_SUCCESS")
                        .messageDetail("Document updated successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete document", description = "Delete a document by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<Void>> deleteDocument(@PathVariable String id) {
        adminDocumentService.deleteDocument(id);

        GenericResponse<Void> response = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_DELETE_SUCCESS")
                        .messageDetail("Document deleted successfully")
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get document statistics", description = "Retrieve comprehensive statistics about documents")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<DocumentStatsResponse>> getDocumentStats() {
        DocumentStatsResponse data = adminDocumentService.getDocumentStats();

        GenericResponse<DocumentStatsResponse> response = GenericResponse.<DocumentStatsResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_STATS_SUCCESS")
                        .messageDetail("Document statistics retrieved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "Download document file", description = "Download the file associated with a document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File downloaded successfully"),
            @ApiResponse(responseCode = "404", description = "File not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<Resource> downloadFile(@PathVariable String id) {
        try {
            AdminDocumentResponse document = adminDocumentService.getDocumentById(id);
            
            if (document.getFilePath() == null || document.getFilePath().isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Path filePath = Paths.get(document.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            
            String contentType = "application/octet-stream";
            if (document.getFileType() != null) {
                switch (document.getFileType().toLowerCase()) {
                    case "pdf":
                        contentType = "application/pdf";
                        break;
                    case "docx":
                        contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                        break;
                    case "txt":
                        contentType = "text/plain";
                        break;
                    case "pptx":
                        contentType = "application/vnd.openxmlformats-officedocument.presentationml.presentation";
                        break;
                }
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + document.getDocumentName() + "." + document.getFileType() + "\"")
                    .body(resource);
                    
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "Approve/Unapprove document", description = "Toggle the approval status of a document")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document approval status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required")
    })
    public ResponseEntity<GenericResponse<AdminDocumentResponse>> approveDocument(@PathVariable String id) {
        AdminDocumentResponse data = adminDocumentService.approveDocument(id);

        GenericResponse<AdminDocumentResponse> response = GenericResponse.<AdminDocumentResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("DOC_UPDATED")
                        .messageDetail("Document approval status updated successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
}
