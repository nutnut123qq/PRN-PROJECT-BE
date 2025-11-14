package com.se.hub.application.projectmanagementservice.exammanagement.repository;

import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectCodeRepository extends JpaRepository<SubjectCode, String> {
    
    /**
     * Find SubjectCode by code
     */
    Optional<SubjectCode> findByCode(String code);
    
    /**
     * Check if SubjectCode exists by code
     */
    boolean existsByCode(String code);
    
    /**
     * Find SubjectCodes by semester and major
     */
    List<SubjectCode> findBySemesterAndMajor(String semester, String major);
    
    /**
     * Find SubjectCodes by semester (optional filter)
     */
    List<SubjectCode> findBySemester(String semester);
    
    /**
     * Find SubjectCodes by major (optional filter)
     */
    List<SubjectCode> findByMajor(String major);
}


