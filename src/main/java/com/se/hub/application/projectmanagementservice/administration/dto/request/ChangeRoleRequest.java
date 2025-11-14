package com.se.hub.application.projectmanagementservice.administration.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeRoleRequest {
    
    @NotBlank(message = "Role name is required")
    private String roleName;
}
