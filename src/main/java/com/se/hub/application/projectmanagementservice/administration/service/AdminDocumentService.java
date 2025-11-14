package com.se.hub.application.projectmanagementservice.administration.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateDocumentRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateDocumentRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminDocumentResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.DocumentStatsResponse;

public interface AdminDocumentService {
    
    /**
     * Get all documents with optional filtering by search text
     */
    PagingResponse<AdminDocumentResponse> getAllDocuments(String searchText, PagingRequest pagingRequest);
    
    /**
     * Get document by ID
     */
    AdminDocumentResponse getDocumentById(String id);
    
    /**
     * Create new document
     */
    AdminDocumentResponse createDocument(CreateDocumentRequest request);
    
    /**
     * Update existing document
     */
    AdminDocumentResponse updateDocument(String id, UpdateDocumentRequest request);
    
    /**
     * Delete document by ID
     */
    void deleteDocument(String id);
    
    /**
     * Get document statistics
     */
    DocumentStatsResponse getDocumentStats();
    
    /**
     * Approve/Unapprove document
     */
    AdminDocumentResponse approveDocument(String id);
}
