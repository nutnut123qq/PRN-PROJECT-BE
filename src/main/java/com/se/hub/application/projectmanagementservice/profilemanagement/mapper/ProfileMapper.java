package com.se.hub.application.projectmanagementservice.profilemanagement.mapper;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateProfileRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ProfileResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


import java.util.List;

/**
 * @author catsocute
 * Profile mapper interface
 * Maps Profile entity to ProfileResponse DTO
 */
@Mapper(componentModel = "spring", uses = {AchievementMapper.class})
public interface ProfileMapper {
    
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "username", target = "username") // Map directly from Profile entity
    @Mapping(source = "user.role.name", target = "userRole")
    @Mapping(source = "user.status", target = "userStatus")
    @Mapping(source = "achievements", target = "achievements")
    ProfileResponse toProfileResponse(Profile profile);

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "username", target = "username") // Map directly from Profile entity
    @Mapping(source = "user.role.name", target = "userRole")
    @Mapping(source = "user.status", target = "userStatus")
    List<ProfileResponse> toListProfileResponse(List<Profile> profiles);

    Profile toProfile(UpdateProfileRequest request);
    void updateProfileFromRequest(@MappingTarget Profile profile, UpdateProfileRequest request);
    
    /**
     * Map username field: Use actual username from Profile entity if available,
     * otherwise fallback to display name (Full Name → Username → Email)
     * Note: This is called AFTER direct mapping, so it will override if username is null
     */
    @AfterMapping
    default void mapDisplayName(@MappingTarget ProfileResponse response, Profile profile) {
        // If username is null or empty after direct mapping, use display name as fallback
        if (response.getUsername() == null || response.getUsername().trim().isEmpty()) {
            String displayName = getDisplayName(profile);
            response.setUsername(displayName);
        }
    }
    
    /**
     * Get display name for user following priority: Full Name → Username → Email
     * @param profile Profile entity
     * @return Display name, never null (returns email if available, otherwise "Unknown")
     */
    default String getDisplayName(Profile profile) {
        if (profile == null) {
            return "Unknown";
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
        
        return "Unknown";
    }
    
    /**
     * Normalize empty strings to null to avoid validation errors
     * Empty strings or strings with length < 2 will fail @Size(min=2) validation, so we convert them to null
     */
    @AfterMapping
    default void normalizeEmptyStrings(@MappingTarget Profile profile, UpdateProfileRequest request) {
        // Normalize fullName: empty string or length < 2 -> null
        // This prevents validation errors since @Size(min=2) requires at least 2 characters
        if (profile.getFullName() != null) {
            String trimmed = profile.getFullName().trim();
            if (trimmed.isEmpty() || trimmed.length() < 2) {
                profile.setFullName(null);
            } else {
                profile.setFullName(trimmed);
            }
        }
        
        // Normalize other string fields that might have validation constraints
        if (profile.getBio() != null && profile.getBio().trim().isEmpty()) {
            profile.setBio(null);
        } else if (profile.getBio() != null) {
            profile.setBio(profile.getBio().trim());
        }
        
        if (profile.getAddress() != null && profile.getAddress().trim().isEmpty()) {
            profile.setAddress(null);
        } else if (profile.getAddress() != null) {
            profile.setAddress(profile.getAddress().trim());
        }
    }
}
