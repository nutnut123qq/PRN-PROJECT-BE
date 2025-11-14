package com.se.hub.application.projectmanagementservice.usermanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.UserConstant;
import com.se.hub.application.projectmanagementservice.usermanagement.dto.request.UpdateUserRoleRequest;
import com.se.hub.application.projectmanagementservice.usermanagement.dto.request.UpdateUserStatusRequest;
import com.se.hub.application.projectmanagementservice.usermanagement.dto.response.UserInfoResponse;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.Role;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.enumration.UserStatus;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.RoleRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserManagementServiceImpl implements UserManagementService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    
    @Override
    @Transactional
    public UserInfoResponse updateUserRole(String userId, UpdateUserRoleRequest request) {
        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        UserConstant.USER_NOT_FOUND
                ));
        
        // Find role
        Role role = roleRepository.findByName(request.getRoleName())
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Role not found: " + request.getRoleName()
                ));
        
        // Update role
        user.setRole(role);
        User updatedUser = userRepository.save(user);
        
        // Build response
        return UserInfoResponse.builder()
                .id(updatedUser.getId())
                .role(updatedUser.getRole() != null ? updatedUser.getRole().getName() : null)
                .status(updatedUser.getStatus() != null ? updatedUser.getStatus().toString() : null)
                .build();
    }
    
    @Override
    @Transactional
    public UserInfoResponse updateUserStatus(String userId, UpdateUserStatusRequest request) {
        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        UserConstant.USER_NOT_FOUND
                ));
        
        // Validate and parse status
        UserStatus newStatus;
        try {
            newStatus = UserStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    "Invalid status: " + request.getStatus() + ". Valid values are: ACTIVE, INACTIVE"
            );
        }
        
        // Update status
        user.setStatus(newStatus);
        User updatedUser = userRepository.save(user);
        
        // Build response
        return UserInfoResponse.builder()
                .id(updatedUser.getId())
                .role(updatedUser.getRole() != null ? updatedUser.getRole().getName() : null)
                .status(updatedUser.getStatus() != null ? updatedUser.getStatus().toString() : null)
                .build();
    }
}

