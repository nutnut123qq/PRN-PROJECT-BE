package com.se.hub.application.projectmanagementservice.documentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Document;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {
    
    /**
     * Search documents by documentName, descript, semester, or major
     * For admin access - returns ALL documents (both approved and unapproved)
     */
    @Query("SELECT d FROM Document d WHERE " +
           "(:searchText IS NULL OR :searchText = '' OR " +
           "LOWER(d.documentName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(d.descript) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(d.semester) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(d.major) LIKE LOWER(CONCAT('%', :searchText, '%')))")
    Page<Document> searchDocuments(@Param("searchText") String searchText, Pageable pageable);
    
    /**
     * Search documents by documentName, descript, semester, or major
     * For public access - only returns approved documents
     */
    @Query("SELECT d FROM Document d WHERE " +
           "d.isApproved = true AND " +
           "(:searchText IS NULL OR :searchText = '' OR " +
           "LOWER(d.documentName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(d.descript) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(d.semester) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(d.major) LIKE LOWER(CONCAT('%', :searchText, '%')))")
    Page<Document> searchDocumentsApproved(@Param("searchText") String searchText, Pageable pageable);
    
    /**
     * Get top 4 most recent documents
     */
    List<Document> findTop4ByOrderByCreatedDateDesc();
    
    /**
     * Get top 5 most recent documents
     */
    List<Document> findTop5ByOrderByCreatedDateDesc();
    
    /**
     * Count documents created after a specific date
     */
    long countByCreatedDateAfter(LocalDateTime date);
    
    /**
     * Search documents by keyword
     * For public access - only returns approved documents
     */
    @Query("SELECT d FROM Document d WHERE " +
           "d.isApproved = true AND " +
           "(LOWER(d.documentName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.descript) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Document> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * Get all documents by subject code ID (only approved documents)
     */
    @Query("SELECT d FROM Document d WHERE d.subjectCode.id = :subjectCodeId AND d.isApproved = true")
    List<Document> findBySubjectCodeId(@Param("subjectCodeId") String subjectCodeId);
    
    /**
     * Get all documents by subject code ID (including unapproved - for admin)
     */
    @Query("SELECT d FROM Document d WHERE d.subjectCode.id = :subjectCodeId")
    List<Document> findBySubjectCodeIdAll(@Param("subjectCodeId") String subjectCodeId);
    
    /**
     * Get top 4 most recent approved documents
     */
    List<Document> findTop4ByIsApprovedTrueOrderByCreatedDateDesc();
    
    /**
     * Get all approved documents with pagination
     */
    @Query("SELECT d FROM Document d WHERE d.isApproved = true")
    Page<Document> findAllApproved(Pageable pageable);
}
