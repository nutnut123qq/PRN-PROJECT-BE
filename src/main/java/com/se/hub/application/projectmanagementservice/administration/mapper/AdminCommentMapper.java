package com.se.hub.application.projectmanagementservice.administration.mapper;

import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminCommentResponse;
import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AdminCommentMapper {
    
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.profile.email", target = "username")
    @Mapping(source = "user.profile.avtUrl", target = "avtUrl")
    AdminCommentResponse toResponse(Comment comment);
    
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.profile.email", target = "username")
    @Mapping(source = "user.profile.avtUrl", target = "avtUrl")
    List<AdminCommentResponse> toListResponse(List<Comment> comments);
}
