package com.se.hub.application.projectmanagementservice.usermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateUserRoleRequest {
    
    @NotBlank(message = "Role name is required")
    private String roleName;
}

