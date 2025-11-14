package com.se.hub.application.projectmanagementservice.documentmanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.documentmanagement.constant.DocumentMessageCodes;
import com.se.hub.application.projectmanagementservice.documentmanagement.constant.DocumentMessageConstants;
import com.se.hub.application.projectmanagementservice.documentmanagement.dto.response.CourseResponse;
import com.se.hub.application.projectmanagementservice.documentmanagement.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("/api/courses")
@Tag(name = "Course Management", description = "APIs for managing courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    @Operation(summary = "Get all courses", description = "Retrieve a paginated list of courses with optional filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_OK, description = DocumentMessageConstants.API_COURSES_RETRIEVED),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_BAD_REQUEST, description = DocumentMessageConstants.API_INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = DocumentMessageCodes.RESPONSE_INTERNAL_SERVER_ERROR, description = DocumentMessageConstants.MESSAGE_INTERNAL_SERVER_ERROR)
    })
    public GenericResponse<Page<CourseResponse>> getAllCourses(
            @RequestParam(required = false) Integer semester,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String courseName,
            Pageable pageable) {
        Page<CourseResponse> data = courseService.getAllCourses(semester, specialization, courseName, pageable);
        return GenericResponse.<Page<CourseResponse>>builder()
                .isSuccess(true)
                .message(new MessageDTO(DocumentMessageCodes.SUCCESS, DocumentMessageConstants.MESSAGE_SUCCESS))
                .data(data)
                .build();
    }
}
