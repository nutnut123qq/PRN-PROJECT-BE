package com.se.hub.application.projectmanagementservice.documentmanagement.service;

import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.DocumentResponse;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DocumentService {
    /**
     * Get documents by course ID with pagination.
     * Virtual Thread Best Practice: Synchronous blocking I/O - virtual thread automatically yields during database query.
     */
    Page<DocumentResponse> getDocumentsByCourseId(String courseId, Pageable pageable);

    /**
     * Get document details by ID.
     * Virtual Thread Best Practice: Synchronous blocking I/O - virtual thread automatically yields during database query.
     */
    DocumentResponse getDocumentDetails(String documentId);

    /**
     * Get 4 suggested documents (excluding the current document).
     * Virtual Thread Best Practice: Synchronous blocking I/O - virtual thread automatically yields during database query.
     */
    List<DocumentResponse> getSuggestedDocuments(String documentId);

    /**
     * Get 4 latest documents by created date.
     * Virtual Thread Best Practice: Synchronous blocking I/O - virtual thread automatically yields during database query.
     */
    List<DocumentResponse> getLatestDocuments();

    /**
     * Get all documents with pagination.
     * Virtual Thread Best Practice: Synchronous blocking I/O - virtual thread automatically yields during database query.
     */
    Page<DocumentResponse> getAllDocuments(Pageable pageable);
    
    /**
     * Get all documents by subject code ID.
     * Virtual Thread Best Practice: Synchronous blocking I/O - virtual thread automatically yields during database query.
     */
    List<DocumentResponse> getDocumentsBySubjectCodeId(String subjectCodeId);
    
    /**
     * Create new document (User endpoint - requires authentication, document will be pending approval).
     * Virtual Thread Best Practice: Synchronous blocking I/O - virtual thread automatically yields during database query.
     */
    DocumentResponse createDocument(com.se.hub.application.projectmanagementservice.administration.dto.request.CreateDocumentRequest request);
}
