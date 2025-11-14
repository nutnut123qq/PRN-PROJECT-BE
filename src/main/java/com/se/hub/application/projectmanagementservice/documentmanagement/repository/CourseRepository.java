package com.se.hub.application.projectmanagementservice.documentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Course;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, String>, JpaSpecificationExecutor<Course> {
    List<Course> findBySemester(Integer semester);

    List<Course> findBySpecialization(String specialization);

    List<Course> findByCourseNameContainingIgnoreCase(String courseName);
}
