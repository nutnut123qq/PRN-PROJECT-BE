package com.se.hub.application.projectmanagementservice.exammanagement.repository;

import com.se.hub.application.projectmanagementservice.exammanagement.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, String> {
    List<ExamQuestion> findByExamIdOrderByCreatedDateAsc(String examId);
    void deleteByExamId(String examId);
    
    /**
     * Find questions by exam ID with answers eagerly loaded to avoid N+1 query problem
     */
    @Query("SELECT DISTINCT eq FROM ExamQuestion eq " +
           "LEFT JOIN FETCH eq.answers " +
           "WHERE eq.examId = :examId " +
           "ORDER BY eq.createdDate ASC")
    List<ExamQuestion> findByExamIdWithAnswers(@Param("examId") String examId);
}
