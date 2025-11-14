package com.se.hub.application.projectmanagementservice.administration.mapper;

import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminUserResponse;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AdminUserMapper {
    
    @Mapping(source = "role.name", target = "roleName")
    @Mapping(source = "status", target = "status")
    AdminUserResponse toResponse(User user);
    
    @Mapping(source = "role.name", target = "roleName")
    @Mapping(source = "status", target = "status")
    List<AdminUserResponse> toListResponse(List<User> users);
}
