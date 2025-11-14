package com.se.hub.application.projectmanagementservice.administration.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.request.ChangeRoleRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.ChangeStatusRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateUserRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateUserRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminUserResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.UserStatsResponse;

public interface AdminUserService {
    
    /**
     * Create new user (admin only)
     *
     * @param request Create user request
     * @return Created user
     */
    AdminUserResponse createUser(CreateUserRequest request);
    
    /**
     * Update user by id
     *
     * @param id User id
     * @param request Update user request
     * @return Updated user
     */
    AdminUserResponse updateUser(String id, UpdateUserRequest request);
    
    /**
     * Get user by id
     *
     * @param id User id
     * @return User details
     */
    AdminUserResponse getUserById(String id);
    
    /**
     * Delete user by id
     *
     * @param id User id
     */
    void deleteUser(String id);
    
    /**
     * Get all users with pagination and filters
     *
     * @param searchText Search text (username or email)
     * @param role Filter by role
     * @param status Filter by status
     * @param pagingRequest Paging request
     * @return Paged users
     */
    PagingResponse<AdminUserResponse> getAllUsers(
            String searchText,
            String role,
            String status,
            PagingRequest pagingRequest
    );
    
    /**
     * Change user role
     *
     * @param id User id
     * @param request Change role request
     * @return Updated user
     */
    AdminUserResponse changeUserRole(String id, ChangeRoleRequest request);
    
    /**
     * Change user status (ban/unban)
     *
     * @param id User id
     * @param request Change status request
     * @return Updated user
     */
    AdminUserResponse changeUserStatus(String id, ChangeStatusRequest request);
    
    /**
     * Get user statistics
     *
     * @return User statistics
     */
    UserStatsResponse getUserStats();
}
