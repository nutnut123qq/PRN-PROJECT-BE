package com.se.hub.application.projectmanagementservice.administration.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.constant.AdminConstant;
import com.se.hub.application.projectmanagementservice.administration.dto.request.ChangeRoleRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.ChangeStatusRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateUserRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateUserRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminUserResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.UserStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @PostMapping
    public ResponseEntity<GenericResponse<AdminUserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        AdminUserResponse data = adminUserService.createUser(request);

        GenericResponse<AdminUserResponse> genericResponse = GenericResponse.<AdminUserResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_CREATED_CODE)
                        .messageDetail(AdminConstant.USER_CREATED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GenericResponse<AdminUserResponse>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRequest request) {

        AdminUserResponse data = adminUserService.updateUser(id, request);

        GenericResponse<AdminUserResponse> genericResponse = GenericResponse.<AdminUserResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_UPDATED_CODE)
                        .messageDetail(AdminConstant.USER_UPDATED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<AdminUserResponse>> getUserById(
            @PathVariable String id) {

        AdminUserResponse data = adminUserService.getUserById(id);

        GenericResponse<AdminUserResponse> genericResponse = GenericResponse.<AdminUserResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.USER_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<GenericResponse<Void>> deleteUser(
            @PathVariable String id) {

        adminUserService.deleteUser(id);

        GenericResponse<Void> genericResponse = GenericResponse.<Void>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_DELETED_CODE)
                        .messageDetail(AdminConstant.USER_DELETED_SUCCESS)
                        .build())
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping
    public ResponseEntity<GenericResponse<PagingResponse<AdminUserResponse>>> getAllUsers(
            @RequestParam(required = false) String searchText,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        SortRequest sortRequest = SortRequest.builder()
                .field(sortBy)
                .direction(direction)
                .build();

        PagingRequest pagingRequest = new PagingRequest(page, size, sortRequest);

        PagingResponse<AdminUserResponse> data = adminUserService.getAllUsers(
                searchText,
                role,
                status,
                pagingRequest
        );

        GenericResponse<PagingResponse<AdminUserResponse>> response = GenericResponse.<PagingResponse<AdminUserResponse>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_LIST_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.USER_LIST_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<GenericResponse<AdminUserResponse>> changeUserRole(
            @PathVariable String id,
            @Valid @RequestBody ChangeRoleRequest request) {

        AdminUserResponse data = adminUserService.changeUserRole(id, request);

        GenericResponse<AdminUserResponse> genericResponse = GenericResponse.<AdminUserResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_ROLE_CHANGED_CODE)
                        .messageDetail(AdminConstant.USER_ROLE_CHANGED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<GenericResponse<AdminUserResponse>> changeUserStatus(
            @PathVariable String id,
            @Valid @RequestBody ChangeStatusRequest request) {

        AdminUserResponse data = adminUserService.changeUserStatus(id, request);

        GenericResponse<AdminUserResponse> genericResponse = GenericResponse.<AdminUserResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_STATUS_CHANGED_CODE)
                        .messageDetail(AdminConstant.USER_STATUS_CHANGED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping("/stats")
    public ResponseEntity<GenericResponse<UserStatsResponse>> getUserStats() {

        UserStatsResponse data = adminUserService.getUserStats();

        GenericResponse<UserStatsResponse> genericResponse = GenericResponse.<UserStatsResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(AdminConstant.USER_STATS_RETRIEVED_CODE)
                        .messageDetail(AdminConstant.USER_STATS_RETRIEVED_SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(genericResponse);
    }
}
