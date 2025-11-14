package com.se.hub.application.projectmanagementservice.exammanagement.repository;

import com.se.hub.application.projectmanagementservice.exammanagement.entity.PracticalExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PracticalExamRepository extends JpaRepository<PracticalExam, String> {
    
    /**
     * Find practical exam by exam ID
     */
    Optional<PracticalExam> findByExamId(String examId);
    
    /**
     * Check if practical exam exists for given exam ID
     */
    boolean existsByExamId(String examId);
    
    /**
     * Delete practical exam by exam ID
     */
    void deleteByExamId(String examId);
    
    /**
     * Search practical exams by keyword
     */
    @Query("SELECT pe FROM PracticalExam pe " +
           "WHERE LOWER(pe.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<PracticalExam> searchByKeyword(@Param("keyword") String keyword);
}
