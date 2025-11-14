package com.se.hub.application.projectmanagementservice.administration.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.constant.AdminConstant;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateBlogRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminBlogResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.BlogStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminBlogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/blogs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminBlogController {

    private final AdminBlogService adminBlogService;

    @PutMapping("/{id}")
    public ResponseEntity<GenericResponse<AdminBlogResponse>> updateBlog(
            @PathVariable String id,
            @Valid @RequestBody UpdateBlogRequest request) {

        AdminBlogResponse data = adminBlogService.updateBlog(id, request);

        GenericResponse<AdminBlogResponse> genericResponse = GenericResponse.<AdminBlogResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.BLOG_UPDATED_CODE)
                        .messageDetail(AdminConstant.BLOG_UPDATED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<AdminBlogResponse>> getBlogById(
            @PathVariable String id) {

        AdminBlogResponse data = adminBlogService.getBlogById(id);

        GenericResponse<AdminBlogResponse> genericResponse = GenericResponse.<AdminBlogResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.BLOG_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.BLOG_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<GenericResponse<Void>> deleteBlog(
            @PathVariable String id) {

        adminBlogService.deleteBlog(id);

        GenericResponse<Void> genericResponse = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.BLOG_DELETED_CODE)
                        .messageDetail(AdminConstant.BLOG_DELETED_SUCCESS)
                        .build())
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping
    public ResponseEntity<GenericResponse<PagingResponse<AdminBlogResponse>>> getAllBlogs(
            @RequestParam(required = false) String searchText,
            @RequestParam(required = false) String author,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        SortRequest sortRequest = SortRequest.builder()
                .field(sortBy)
                .direction(direction)
                .build();

        PagingRequest pagingRequest = new PagingRequest(page, size, sortRequest);

        PagingResponse<AdminBlogResponse> data = adminBlogService.getAllBlogs(
                searchText,
                author,
                pagingRequest
        );

        GenericResponse<PagingResponse<AdminBlogResponse>> response = GenericResponse.<PagingResponse<AdminBlogResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.BLOG_LIST_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.BLOG_LIST_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    public ResponseEntity<GenericResponse<BlogStatsResponse>> getBlogStats() {

        BlogStatsResponse data = adminBlogService.getBlogStats();

        GenericResponse<BlogStatsResponse> genericResponse = GenericResponse.<BlogStatsResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.BLOG_STATS_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.BLOG_STATS_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }
    
    @PostMapping("/sync-counts")
    public ResponseEntity<GenericResponse<String>> syncAllBlogCounts() {

        adminBlogService.syncAllBlogCounts();

        GenericResponse<String> genericResponse = GenericResponse.<String>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode("M001")
                        .messageDetail("Successfully synced all blog counts")
                        .build())
                .data("All blog counts have been synchronized")
                .build();

        return ResponseEntity.ok(genericResponse);
    }
    
    @PutMapping("/{id}/approve")
    public ResponseEntity<GenericResponse<AdminBlogResponse>> approveBlog(
            @PathVariable String id) {

        AdminBlogResponse data = adminBlogService.approveBlog(id);

        GenericResponse<AdminBlogResponse> genericResponse = GenericResponse.<AdminBlogResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.BLOG_UPDATED_CODE)
                        .messageDetail("Blog approved successfully")
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }
}
