package com.se.hub.application.projectmanagementservice.documentmanagement.service.impl;

import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Course;
import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.CourseResponse;
import com.se.hub.application.projectmanagementservice.documentmanagement.mapper.CourseMapper;
import com.se.hub.application.projectmanagementservice.documentmanagement.repository.CourseRepository;
import com.se.hub.application.projectmanagementservice.documentmanagement.service.CourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl implements CourseService {
    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public Page<CourseResponse> getAllCourses(Integer semester, String specialization, String courseName,
            Pageable pageable) {
        Specification<Course> spec = Specification.where(null);
        if (semester != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("semester"), semester));
        }
        if (specialization != null && !specialization.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("specialization"), specialization));
        }
        if (courseName != null && !courseName.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("courseName")),
                    "%" + courseName.toLowerCase() + "%"));
        }
        return courseRepository.findAll(spec, pageable).map(CourseMapper::toDto);
    }
}
