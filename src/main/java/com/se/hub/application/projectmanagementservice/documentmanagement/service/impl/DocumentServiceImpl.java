package com.se.hub.application.projectmanagementservice.documentmanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.documentmanagement.constant.DocumentMessageCodes;
import com.se.hub.application.projectmanagementservice.documentmanagement.constant.DocumentMessageConstants;
import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.DocumentResponse;
import com.se.hub.application.projectmanagementservice.documentmanagement.exception.DocumentException;
import com.se.hub.application.projectmanagementservice.documentmanagement.mapper.DocumentMapper;
import com.se.hub.application.projectmanagementservice.documentmanagement.repository.DocumentRepository;
import com.se.hub.application.projectmanagementservice.documentmanagement.service.DocumentService;
import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Document;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.SubjectCodeRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

/**
 * Document Service Implementation.
 * 
 * Virtual Thread Best Practice: All methods use synchronous blocking I/O operations.
 * Virtual threads automatically yield during database queries, allowing high concurrency
 * without blocking platform threads. This approach is simpler and more performant than
 * using CompletableFuture wrappers.
 */
@Slf4j
@Service
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final UserRepository userRepository;
    private final SubjectCodeRepository subjectCodeRepository;

    public DocumentServiceImpl(DocumentRepository documentRepository, DocumentMapper documentMapper,
                               UserRepository userRepository, SubjectCodeRepository subjectCodeRepository) {
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
        this.userRepository = userRepository;
        this.subjectCodeRepository = subjectCodeRepository;
    }

    /**
     * Get documents by course ID with pagination.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread automatically yields when waiting for database response,
     * allowing thousands of concurrent requests without blocking platform threads.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<DocumentResponse> getDocumentsByCourseId(String courseId, Pageable pageable) {
        log.debug("Fetching documents for courseId={} with pageable={}", courseId, pageable);
        // Blocking I/O - virtual thread yields here during database query
        // Course relationship removed - returning only approved documents for public access
        return documentRepository.findAllApproved(pageable).map(documentMapper::toDto);
    }

    /**
     * Get document details by ID.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentDetails(String documentId) {
        log.debug("Fetching document details for id={}", documentId);
        // Blocking I/O - virtual thread yields here
        Document document = getDocumentOrThrow(documentId);
        
        // Only return approved documents for public access
        if (document.getIsApproved() == null || !document.getIsApproved()) {
            log.warn("Attempted to access unapproved document id={}", documentId);
            throw new DocumentException(
                    DocumentMessageCodes.DOC_NOT_FOUND,
                    String.format(DocumentMessageConstants.DOC_NOT_FOUND_MESSAGE, documentId));
        }
        
        return documentMapper.toDto(document);
    }

    /**
     * Get suggested documents (excluding the current document).
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O with multiple database queries.
     * Virtual threads yield during each blocking operation, enabling high concurrency.
     */
    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getSuggestedDocuments(String documentId) {
        log.debug("Fetching suggested documents for id={}", documentId);
        // Blocking I/O - virtual thread yields here
        getDocumentOrThrow(documentId);
        
        // Blocking I/O - virtual thread yields here (only approved documents)
        return documentRepository.findTop4ByIsApprovedTrueOrderByCreatedDateDesc()
                .stream()
                .filter(doc -> !doc.getId().equals(documentId))
                .map(documentMapper::toDto)
                .toList();
    }

    /**
     * Get latest documents by created date (only approved).
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * Virtual threads yield during database query, enabling high concurrency.
     */
    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getLatestDocuments() {
        log.debug("Fetching latest documents");
        // Blocking I/O - virtual thread yields here (only approved documents)
        return documentRepository.findTop4ByIsApprovedTrueOrderByCreatedDateDesc()
                .stream()
                .map(documentMapper::toDto)
                .toList();
    }

    /**
     * Get all documents with pagination.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * Virtual threads yield during database query, enabling high concurrency.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<DocumentResponse> getAllDocuments(Pageable pageable) {
        log.info("[DocumentService.getAllDocuments] Request - page: {}, size: {}", 
                pageable.getPageNumber(), pageable.getPageSize());
        // Blocking I/O - virtual thread yields here (only approved documents)
        Page<Document> page = documentRepository.findAllApproved(pageable);
        
        log.info("[DocumentService.getAllDocuments] Repository returned - totalElements: {}, totalPages: {}, contentSize: {}",
                page.getTotalElements(), page.getTotalPages(), page.getContent().size());
        
        return page.map(documentMapper::toDto);
    }

    /**
     * Get all documents by subject code ID.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * Virtual threads yield during database query, enabling high concurrency.
     */
    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsBySubjectCodeId(String subjectCodeId) {
        log.info("[DocumentService.getDocumentsBySubjectCodeId] Request - subjectCodeId: {}", subjectCodeId);
        // Blocking I/O - virtual thread yields here (only approved documents)
        List<Document> documents = documentRepository.findBySubjectCodeId(subjectCodeId);
        
        log.info("[DocumentService.getDocumentsBySubjectCodeId] Repository returned {} documents", documents.size());
        
        return documents.stream()
                .map(documentMapper::toDto)
                .toList();
    }

    /**
     * Create new document (User endpoint - requires authentication, document will be pending approval).
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     */
    @Override
    @Transactional
    public DocumentResponse createDocument(com.se.hub.application.projectmanagementservice.administration.dto.request.CreateDocumentRequest request) {
        log.info("Creating document with request: {}", request);

        // Get current user ID from SecurityContext
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "User not found"
                ));

        // Get or set SubjectCode if provided
        SubjectCode subjectCode = null;
        if (request.getSubjectCodeId() != null && !request.getSubjectCodeId().isEmpty()) {
            subjectCode = subjectCodeRepository.findById(request.getSubjectCodeId())
                    .orElseThrow(() -> new AppException(
                            MessageCodeConstant.M003_NOT_FOUND,
                            "SubjectCode not found"
                    ));
        }

        Document document = new Document();
        document.setDocumentName(request.getDocumentName());
        document.setDescript(request.getDescript());
        document.setSubjectCode(subjectCode);
        
        // Set semester and major from SubjectCode if available, otherwise use request values
        if (subjectCode != null) {
            document.setSemester(subjectCode.getSemester());
            document.setMajor(subjectCode.getMajor());
        } else {
            document.setSemester(request.getSemester());
            document.setMajor(request.getMajor());
        }
        
        document.setUploadedBy(user.getId());
        
        // Set file information if provided
        if (request.getFilePath() != null) {
            document.setFilePath(request.getFilePath());
            document.setFileType(request.getFileType());
            document.setFileSize(request.getFileSize());
        }
        
        // User creates document - pending approval
        document.setIsApproved(false);

        Document savedDocument = documentRepository.save(document);
        log.info("Document created successfully with ID: {}", savedDocument.getId());
        
        return documentMapper.toDto(savedDocument);
    }

    /**
     * Get document by ID or throw exception if not found.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     */
    private Document getDocumentOrThrow(String documentId) {
        // Blocking I/O - virtual thread yields here
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentException(
                        DocumentMessageCodes.DOC_NOT_FOUND,
                        String.format(DocumentMessageConstants.DOC_NOT_FOUND_MESSAGE, documentId)));
    }
}
