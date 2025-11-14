package com.se.hub.application.projectmanagementservice.documentmanagement.service;

import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.CourseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CourseService {
    Page<CourseResponse> getAllCourses(Integer semester, String specialization, String courseName, Pageable pageable);
}
