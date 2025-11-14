package com.se.hub.application.projectmanagementservice.blogmanagement.mapper;

import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogValidationMessages;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.BlogResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BlogMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(target = "username", ignore = true) // Will be set in @AfterMapping
    @Mapping(source = "user.profile.avtUrl", target = "avtUrl")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    BlogResponse toBlogResponse(Blog blog);

    @Mapping(source = "user.id", target = "userId")
    @Mapping(target = "username", ignore = true) // Will be set in @AfterMapping
    @Mapping(source = "user.profile.avtUrl", target = "avtUrl")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    List<BlogResponse> toListBlogResponse(List<Blog> blogs);
    
    @AfterMapping
    default void mapDisplayName(@MappingTarget BlogResponse response, Blog blog) {
        if (blog.getUser() != null && blog.getUser().getProfile() != null) {
            Profile profile = blog.getUser().getProfile();
            String displayName = getDisplayName(profile);
            response.setUsername(displayName);
        } else {
            // Fallback if user or profile is null
            response.setUsername(BlogValidationMessages.UNKNOWN_DISPLAY_NAME);
        }
    }
    
    /**
     * Get display name for user following priority: Full Name → Username → Email
     * @param profile Profile entity
     * @return Display name, never null (returns email if available, otherwise "Unknown")
     */
    default String getDisplayName(Profile profile) {
        if (profile == null) {
            return BlogValidationMessages.UNKNOWN_DISPLAY_NAME;
        }
        
        // Priority 1: Full Name
        if (profile.getFullName() != null && !profile.getFullName().trim().isEmpty()) {
            return profile.getFullName().trim();
        }
        // Priority 2: Username
        if (profile.getUsername() != null && !profile.getUsername().trim().isEmpty()) {
            return profile.getUsername().trim();
        }
        // Priority 3: Email
        if (profile.getEmail() != null && !profile.getEmail().trim().isEmpty()) {
            return profile.getEmail().trim();
        }
        
        return BlogValidationMessages.UNKNOWN_DISPLAY_NAME;
    }
}
