package com.se.hub.application.projectmanagementservice.exammanagement.repository;

import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.enumeration.ExamType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, String> {
    
    /**
     * Find exams by exam type with pagination
     */
    Page<Exam> findByExamType(String examType, Pageable pageable);
    
    /**
     * Search exams by keyword in name, code, or description with optional exam type filter
     * Only returns approved exams for public access
     */
    @Query("SELECT e FROM Exam e LEFT JOIN e.subjectCode sc WHERE " +
           "e.isApproved = true AND " +
           "(:examType IS NULL OR :examType = '' OR e.examType = :examType) AND " +
           "(:searchText IS NULL OR :searchText = '' OR " +
           "LOWER(e.examName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "(sc IS NOT NULL AND LOWER(sc.code) LIKE LOWER(CONCAT('%', :searchText, '%'))))")
    Page<Exam> searchExams(@Param("examType") String examType, 
                           @Param("searchText") String searchText, 
                           Pageable pageable);
    
    /**
     * Search exams by keyword in name, code, or description with optional exam type filter
     * For admin access - returns ALL exams (both approved and unapproved)
     */
    @Query("SELECT e FROM Exam e LEFT JOIN e.subjectCode sc WHERE " +
           "(:examType IS NULL OR :examType = '' OR e.examType = :examType) AND " +
           "(:searchText IS NULL OR :searchText = '' OR " +
           "LOWER(e.examName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "(sc IS NOT NULL AND LOWER(sc.code) LIKE LOWER(CONCAT('%', :searchText, '%'))))")
    Page<Exam> searchExamsForAdmin(@Param("examType") String examType, 
                                   @Param("searchText") String searchText, 
                                   Pageable pageable);
    
    /**
     * Find related practical exams by matching major or semester, excluding the current exam
     * Only returns approved exams for public access
     */
    @Query("SELECT e FROM Exam e WHERE e.examType = 'PRACTICAL' AND e.isApproved = true AND e.id <> :id AND (" +
           "(:major IS NOT NULL AND e.major = :major) OR (" +
           ":semester IS NOT NULL AND e.semester = :semester))")
    Page<Exam> findRelatedPracticalExams(@Param("id") String id,
                                         @Param("major") String major,
                                         @Param("semester") String semester,
                                         Pageable pageable);
    
    /**
     * Find related final exams by matching major or semester, excluding the current exam
     * Only returns approved exams for public access
     */
    @Query("SELECT e FROM Exam e WHERE e.examType = 'FINAL' AND e.isApproved = true AND e.id <> :id AND (" +
           "(:major IS NOT NULL AND e.major = :major) OR (" +
           ":semester IS NOT NULL AND e.semester = :semester))")
    Page<Exam> findRelatedFinalExams(@Param("id") String id,
                                     @Param("major") String major,
                                     @Param("semester") String semester,
                                     Pageable pageable);
    
    /**
     * Count exams by exam type
     */
    Long countByExamType(String examType);
    
    /**
     * Count exams created after a specific date
     */
    Long countByCreatedDateAfter(LocalDateTime date);
    
    /**
     * Find top 5 recent exams ordered by created date
     */
    List<Exam> findTop5ByOrderByCreatedDateDesc();
    
    /**
     * Check if subject code exists (by SubjectCode code)
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Exam e WHERE e.subjectCode.code = :subjectCode")
    boolean existsBySubjectCode(@Param("subjectCode") String subjectCode);
    
    /**
     * Check if subject code exists excluding specific exam ID
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Exam e WHERE e.subjectCode.code = :subjectCode AND e.id != :examId")
    boolean existsBySubjectCodeAndIdNot(@Param("subjectCode") String subjectCode, @Param("examId") String examId);
    
    /**
     * Find exam by subject code (by SubjectCode code)
     */
    @Query("SELECT e FROM Exam e WHERE e.subjectCode.code = :subjectCode")
    Optional<Exam> findBySubjectCode(@Param("subjectCode") String subjectCode);
    
    /**
     * Search exams by keyword
     * For public access - only returns approved exams
     */
    @Query("SELECT e FROM Exam e LEFT JOIN e.subjectCode sc WHERE " +
           "e.isApproved = true AND " +
           "(LOWER(e.examName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "(sc IS NOT NULL AND LOWER(sc.code) LIKE LOWER(CONCAT('%', :keyword, '%'))))")
    List<Exam> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * Find exams by SubjectCode ID
     * Only returns approved exams for public access
     */
    @Query("SELECT e FROM Exam e WHERE e.subjectCode.id = :subjectCodeId AND e.isApproved = true")
    List<Exam> findBySubjectCodeId(@Param("subjectCodeId") String subjectCodeId);
    
    /**
     * Count exams by SubjectCode ID
     */
    @Query("SELECT COUNT(e) FROM Exam e WHERE e.subjectCode.id = :subjectCodeId")
    long countBySubjectCodeId(@Param("subjectCodeId") String subjectCodeId);
}
