package com.se.hub.application.projectmanagementservice.usermanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.UserConstant;
import com.se.hub.application.projectmanagementservice.usermanagement.dto.request.UpdateUserRoleRequest;
import com.se.hub.application.projectmanagementservice.usermanagement.dto.request.UpdateUserStatusRequest;
import com.se.hub.application.projectmanagementservice.usermanagement.dto.response.UserInfoResponse;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserManagementController {
    
    private final UserManagementService userManagementService;
    
    /**
     * Update user role (Admin only)
     * 
     * @param userId User ID
     * @param request Update role request
     * @return Updated user info
     */
    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<UserInfoResponse>> updateUserRole(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        
        UserInfoResponse data = userManagementService.updateUserRole(userId, request);
        
        GenericResponse<UserInfoResponse> genericResponse = GenericResponse.<UserInfoResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(UserConstant.USER_CREATED_SUCCESS_CODE)
                        .messageDetail("User role updated successfully")
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(genericResponse);
    }
    
    /**
     * Update user status (Admin only)
     * 
     * @param userId User ID
     * @param request Update status request
     * @return Updated user info
     */
    @PutMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GenericResponse<UserInfoResponse>> updateUserStatus(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        
        UserInfoResponse data = userManagementService.updateUserStatus(userId, request);
        
        GenericResponse<UserInfoResponse> genericResponse = GenericResponse.<UserInfoResponse>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(UserConstant.USER_CREATED_SUCCESS_CODE)
                        .messageDetail("User status updated successfully")
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(genericResponse);
    }
}

