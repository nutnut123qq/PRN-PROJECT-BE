package com.se.hub.application.projectmanagementservice.profilemanagement.mapper;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserLevel;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.UserLevelResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

/**
 * UserLevel mapper interface
 * Maps UserLevel entity to UserLevelResponse DTO
 */
@Mapper(componentModel = "spring")
public interface UserLevelMapper {
    UserLevelResponse toUserLevelResponse(UserLevel userLevel);
    UserLevel toUserLevel(CreateUserLevelRequest request);
    void updateUserLevelFromRequest(UpdateUserLevelRequest request, @MappingTarget UserLevel userLevel);
}
