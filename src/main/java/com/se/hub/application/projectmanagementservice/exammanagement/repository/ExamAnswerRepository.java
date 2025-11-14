package com.se.hub.application.projectmanagementservice.exammanagement.repository;

import com.se.hub.application.projectmanagementservice.exammanagement.entity.ExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, String> {
}
