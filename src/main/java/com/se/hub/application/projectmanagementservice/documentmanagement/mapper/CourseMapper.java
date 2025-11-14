package com.se.hub.application.projectmanagementservice.documentmanagement.mapper;

import com.se.hub.application.projectmanagementservice.documentmanagement.entity.Course;
import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.CourseResponse;

public class CourseMapper {
    public static CourseResponse toDto(Course course) {
        if (course == null)
            return null;
        CourseResponse dto = new CourseResponse();
        dto.setId(course.getId());
        dto.setCourseName(course.getCourseName());
        dto.setSpecialization(course.getSpecialization());
        dto.setSemester(course.getSemester());
        dto.setYear(course.getYear());
        dto.setDescription(course.getDescription());
        return dto;
    }
}
