package com.se.hub.application.projectmanagementservice.administration.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.service.FileStorageService;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateDocumentRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateDocumentRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminDocumentResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.DocumentStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminDocumentService;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.SubjectCodeMapper;
import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Document;
import com.se.hub.application.projectmanagementservice.documentmanagement.repository.DocumentRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.SubjectCodeRepository;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.CommentService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminDocumentServiceImpl implements AdminDocumentService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final CommentService commentService;
    private final FileStorageService fileStorageService;
    private final SubjectCodeRepository subjectCodeRepository;
    private final SubjectCodeMapper subjectCodeMapper;

    @Override
    public PagingResponse<AdminDocumentResponse> getAllDocuments(
            String searchText,
            PagingRequest pagingRequest
    ) {
        Sort sort = pagingRequest.getSortRequest() != null
                ? PagingUtil.createSort(pagingRequest)
                : Sort.by(Sort.Direction.DESC, "createdDate");

        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );

        Page<Document> page = documentRepository.searchDocuments(searchText, pageRequest);
        List<AdminDocumentResponse> items = page.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PagingResponse<>(
                items,
                pagingRequest,
                page.getTotalElements()
        );
    }

    @Override
    public AdminDocumentResponse getDocumentById(String id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Document not found"
                ));

        return mapToResponse(document);
    }

    @Override
    @Transactional
    public AdminDocumentResponse createDocument(CreateDocumentRequest request) {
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
        
        // Admin creates document - automatically approved
        document.setIsApproved(true);

        Document savedDocument = documentRepository.save(document);
        
        log.info("Document created successfully with ID: {}", savedDocument.getId());
        
        return mapToResponse(savedDocument);
    }

    @Override
    @Transactional
    public AdminDocumentResponse updateDocument(String id, UpdateDocumentRequest request) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Document not found"
                ));

        // Get or set SubjectCode if provided
        if (request.getSubjectCodeId() != null && !request.getSubjectCodeId().isEmpty()) {
            SubjectCode subjectCode = subjectCodeRepository.findById(request.getSubjectCodeId())
                    .orElseThrow(() -> new AppException(
                            MessageCodeConstant.M003_NOT_FOUND,
                            "SubjectCode not found"
                    ));
            document.setSubjectCode(subjectCode);
            // Auto-fill semester and major from SubjectCode
            document.setSemester(subjectCode.getSemester());
            document.setMajor(subjectCode.getMajor());
        } else {
            // If no SubjectCode provided, use request values
            document.setSubjectCode(null);
            document.setSemester(request.getSemester());
            document.setMajor(request.getMajor());
        }
        
        document.setDocumentName(request.getDocumentName());
        document.setDescript(request.getDescript());
        
        // Update file information if provided
        if (request.getFilePath() != null) {
            document.setFilePath(request.getFilePath());
            document.setFileType(request.getFileType());
            document.setFileSize(request.getFileSize());
        }

        log.info("Updating document {} - Name: {}", id, request.getDocumentName());
        
        Document updatedDocument = documentRepository.save(document);
        return mapToResponse(updatedDocument);
    }

    @Override
    @Transactional
    public void deleteDocument(String id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Document not found"
                ));

        // Delete associated file if exists
        if (document.getFilePath() != null && !document.getFilePath().isEmpty()) {
            try {
                fileStorageService.deleteFile(document.getFilePath());
                log.info("Deleted file: {}", document.getFilePath());
            } catch (Exception e) {
                log.error("Failed to delete file: {}", document.getFilePath(), e);
                // Continue with document deletion even if file deletion fails
            }
        }

        // Delete all comments associated with this document
        commentService.deleteAllByTarget("DOCUMENT", id);

        documentRepository.delete(document);
    }

    @Override
    public DocumentStatsResponse getDocumentStats() {
        long totalDocuments = documentRepository.count();

        // Count documents created in last 7 days
        LocalDateTime last7Days = LocalDate.now().minusDays(7).atStartOfDay();
        long documentsCreatedLast7Days = documentRepository.countByCreatedDateAfter(last7Days);

        // Count documents created this month
        LocalDateTime monthStart = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
        long documentsCreatedThisMonth = documentRepository.countByCreatedDateAfter(monthStart);

        // Get 5 most recent documents
        List<AdminDocumentResponse> recentDocuments = documentRepository.findTop5ByOrderByCreatedDateDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        DocumentStatsResponse stats = new DocumentStatsResponse();
        stats.setTotalDocuments(totalDocuments);
        stats.setDocumentsCreatedLast7Days(documentsCreatedLast7Days);
        stats.setDocumentsCreatedThisMonth(documentsCreatedThisMonth);
        stats.setRecentDocuments(recentDocuments);
        
        return stats;
    }

    /**
     * Map Document entity to AdminDocumentResponse
     */
    private AdminDocumentResponse mapToResponse(Document document) {
        AdminDocumentResponse response = new AdminDocumentResponse();
        response.setId(document.getId());
        response.setDocumentName(document.getDocumentName());
        response.setDescript(document.getDescript());
        response.setSemester(document.getSemester());
        response.setMajor(document.getMajor());
        response.setUploadedBy(document.getUploadedBy());
        response.setCreatedDate(document.getCreatedDate());
        response.setModifiedDate(document.getUpdatedDate());
        
        // Map SubjectCode if exists
        if (document.getSubjectCode() != null) {
            response.setSubjectCode(subjectCodeMapper.toSubjectCodeResponse(document.getSubjectCode()));
        }
        
        // Set file information
        response.setFilePath(document.getFilePath());
        response.setFileType(document.getFileType());
        response.setFileSize(document.getFileSize());
        
        // Build file URL if filePath exists
        if (document.getFilePath() != null && !document.getFilePath().isEmpty()) {
            String filename = document.getFilePath().substring(document.getFilePath().lastIndexOf("/") + 1);
            response.setFileUrl("/api/files/" + filename);
        }
        
        // Set approval status
        response.setIsApproved(document.getIsApproved());

        // Get uploader information
        if (document.getUploadedBy() != null) {
            userRepository.findById(document.getUploadedBy()).ifPresent(user -> {
                // Use profile fullName if available, otherwise use user ID
                String uploaderName = user.getId();
                if (user.getProfile() != null && user.getProfile().getFullName() != null) {
                    uploaderName = user.getProfile().getFullName();
                }
                response.setUploaderName(uploaderName);
                // Get email from profile if available
                String uploaderEmail = null;
                if (user.getProfile() != null && user.getProfile().getEmail() != null) {
                    uploaderEmail = user.getProfile().getEmail();
                }
                response.setUploaderEmail(uploaderEmail);
            });
        }

        return response;
    }
    
    @Override
    @Transactional
    public AdminDocumentResponse approveDocument(String id) {
        log.info("Approving document with id: {}", id);
        
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Document not found"
                ));
        
        // Toggle approval status
        document.setIsApproved(!document.getIsApproved());
        
        Document updatedDocument = documentRepository.save(document);
        log.info("Document approval status updated. ID: {}, Approved: {}", updatedDocument.getId(), updatedDocument.getIsApproved());
        
        return mapToResponse(updatedDocument);
    }
}
