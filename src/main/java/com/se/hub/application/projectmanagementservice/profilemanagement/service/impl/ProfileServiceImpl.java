package com.se.hub.application.projectmanagementservice.profilemanagement.service.impl;

import com.se.hub.application.common.constant.GlobalVariable;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.JwtUtil;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.DefaultProfileConstant;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserLevel;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserStats;
import com.se.hub.application.projectmanagementservice.profilemanagement.enumration.Gender;
import com.se.hub.application.projectmanagementservice.profilemanagement.enumration.Level;
import com.se.hub.application.projectmanagementservice.profilemanagement.mapper.ProfileMapper;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.FollowRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.ProfileRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.UserLevelRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateDefaultProfileRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateUserStatsRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateProfileRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FtesProfileResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FtesUserInfoResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ProfileResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.FtesProfileService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.ProfileService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProfileServiceImpl implements ProfileService {
    ProfileRepository profileRepository;
    UserRepository userRepository;
    ProfileMapper profileMapper;
    UserStatsService userStatsService;
    UserLevelRepository userLevelRepository;
    FollowRepository followRepository;
    FtesProfileService ftesProfileService;

    @Override
    @Transactional
    public void createDefaultProfile(CreateDefaultProfileRequest request) {
        // Load user from database
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User not found"));
        
        //validation
        validateUserForProfileCreation(user);

        // Create default profile with user stats
        createDefaultProfileIfNotExists(user);
    }

    @Override
    @Transactional
    public ProfileResponse updateProfile(UpdateProfileRequest request) {
        log.info("Updating profile for current user");
        String currentUserId = JwtUtil.getCurrentUserId();
        Profile profile = getProfileByCurrentUser();
        
        // Authorization check: user can only update their own profile
        if (!profile.getUser().getId().equals(currentUserId)) {
            log.warn("User {} attempted to update profile {} which belongs to user {}", 
                    currentUserId, profile.getId(), profile.getUser().getId());
            throw new AppException(MessageCodeConstant.M008_BAD_REQUEST, "You can only update your own profile");
        }
        
        profileMapper.updateProfileFromRequest(profile, request);
        // Normalize empty strings to null before saving to avoid validation errors
        normalizeProfileStrings(profile);
        Profile savedProfile = profileRepository.save(profile);
        ProfileResponse response = profileMapper.toProfileResponse(savedProfile);
        enrichWithFollowStats(response, savedProfile.getUser());
        log.debug("Profile updated successfully");
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getDetailProfileByUserId(String userId) {
        log.debug("Getting profile by userId: {}", userId);
        
        // Try to find existing profile with all relations loaded
        Profile profile = profileRepository.findByUserIdWithRelations(userId)
                .orElseThrow(() -> {
                    log.warn("Profile not found for user {}. Profile should be created explicitly via createDefaultProfile endpoint.", userId);
                    return new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user");
                });

        // Achievements are already loaded via JOIN FETCH, no need to recalculate
        ProfileResponse response = profileMapper.toProfileResponse(profile);
        enrichWithFollowStats(response, profile.getUser());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getDetailProfileByProfileId(String profileId) {
        log.debug("Getting profile by profileId: {}", profileId);
        
        // Use optimized query with all relations loaded
        Profile profile = profileRepository.findByIdWithRelations(profileId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
        
        // Achievements are already loaded via JOIN FETCH, no need to recalculate
        ProfileResponse response = profileMapper.toProfileResponse(profile);
        enrichWithFollowStats(response, profile.getUser());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PagingResponse<ProfileResponse> getAllProfiles(PagingRequest pagingRequest) {
        log.debug("Getting all profiles with paging: page={}, size={}", pagingRequest.getPage(), pagingRequest.getSize());
        Pageable pageable = PageRequest.of(
                pagingRequest.getPage() - GlobalVariable.PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                PagingUtil.createSort(pagingRequest));
        
        // Use optimized query with JOIN FETCH to avoid N+1 problem
        Page<Profile> profilePage = profileRepository.findAllWithRelations(pageable);
        
        return PagingResponse.<ProfileResponse>builder()
                .content(profilePage.getContent().stream()
                        .map(profileMapper::toProfileResponse)
                        .toList())
                .request(pagingRequest)
                .totalElement(profilePage.getTotalElements())
                .build();
    }

    @Override
    @Transactional
    public ProfileResponse getMyProfile() {
        String currentUserId = getCurrentUserId();
        log.debug("Getting current user's profile: {}", currentUserId);
        
        // Try to get existing profile with all relations loaded
        Profile profile = profileRepository.findByUserIdWithRelations(currentUserId)
                .orElseGet(() -> {
                    log.info("Profile not found for current user {}. Creating new profile and syncing from FTES.", currentUserId);
                    return createProfileAndSyncFromFtes(currentUserId);
                });
        
        // CRITICAL: Normalize immediately after loading to fix any invalid data from database
        // This must happen BEFORE syncProfileFromFtes to ensure we start with a clean state
        log.debug("Normalizing profile after load. Current fullName: '{}' (length: {})", 
                profile.getFullName(), 
                profile.getFullName() != null ? profile.getFullName().length() : 0);
        
        // Fix invalid fullName immediately if it exists (length < 2)
        // This fixes corrupted data that may exist in the database
        boolean needsFix = false;
        if (profile.getFullName() != null) {
            String trimmed = profile.getFullName().trim();
            if (trimmed.length() < 2) {
                log.warn("Found invalid fullName in database (length: {}), fixing by setting to null. Profile ID: {}, Value: '{}'", 
                        trimmed.length(), profile.getId(), profile.getFullName());
                profile.setFullName(null);
                needsFix = true;
            }
        }
        
        // If we fixed invalid data, save immediately to persist the fix
        if (needsFix && profile.getId() != null) {
            try {
                profileRepository.save(profile);
                profileRepository.flush();
                log.info("Fixed and saved invalid fullName in database for profile ID: {}", profile.getId());
            } catch (Exception e) {
                log.error("Failed to fix invalid fullName in database for profile ID: {}. Error: {}", 
                        profile.getId(), e.getMessage());
                // Continue anyway - we'll try to fix it again later
            }
        }
        
        normalizeProfileStrings(profile);
        
        // Sync necessary fields from FTES if profile exists
        // Note: syncProfileFromFtes normalizes and saves the profile if FTES data is available
        syncProfileFromFtes(profile, currentUserId);
        
        // Additional normalize to ensure all fields are normalized after sync
        // This is important to prevent validation errors from empty strings
        normalizeProfileStrings(profile);
        
        // Final safety check: ensure fullName is valid before any database operations
        String fullNameBeforeCheck = profile.getFullName();
        if (profile.getFullName() != null) {
            String trimmed = profile.getFullName().trim();
            if (trimmed.length() < 2) {
                log.warn("FullName has length < 2 in getMyProfile, setting to null. Value: '{}' (trimmed length: {})", 
                        fullNameBeforeCheck, trimmed.length());
                profile.setFullName(null);
            } else if (!profile.getFullName().equals(trimmed)) {
                profile.setFullName(trimmed);
            }
        }
        
        // Log final state before save
        log.debug("Before save - Profile ID: {}, fullName: '{}' (length: {})", 
                profile.getId(),
                profile.getFullName(),
                profile.getFullName() != null ? profile.getFullName().length() : 0);
        
        // Save profile if it was normalized (to persist any null conversions from empty strings)
        // This ensures validation won't fail on subsequent operations (like enrichWithFollowStats)
        if (profile.getId() != null) {
            try {
                profileRepository.save(profile);
                // Flush to ensure changes are persisted before any subsequent queries
                profileRepository.flush();
                log.debug("Successfully saved and flushed profile for userId: {}", currentUserId);
            } catch (Exception e) {
                log.error("Failed to save normalized profile for userId: {}. Error: {}", currentUserId, e.getMessage());
                log.error("Profile state at error - ID: {}, fullName: '{}' (length: {})", 
                        profile.getId(),
                        profile.getFullName(),
                        profile.getFullName() != null ? profile.getFullName().length() : 0);
                
                // If save fails due to validation, force set fullName to null and retry
                if (profile.getFullName() != null) {
                    String trimmed = profile.getFullName().trim();
                    if (trimmed.length() < 2) {
                        log.warn("Retry: Setting fullName to null due to length < 2. Original value: '{}' (length: {})", 
                                profile.getFullName(), trimmed.length());
                        profile.setFullName(null);
                        profileRepository.save(profile);
                        profileRepository.flush();
                        log.info("Successfully saved profile after setting fullName to null");
                    } else {
                        throw e;
                    }
                } else {
                    throw e;
                }
            }
        }
        
        // Achievements are already loaded via JOIN FETCH, no need to recalculate
        ProfileResponse response = profileMapper.toProfileResponse(profile);
        enrichWithFollowStats(response, profile.getUser());
        return response;
    }
    
    /**
     * Create new profile and sync data from FTES
     * If FTES sync fails, creates an empty profile with default values from DB
     */
    private Profile createProfileAndSyncFromFtes(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "User not found"));
        
        // Create default profile
        UserLevel userLevel = getDefaultUserLevel();
        Profile profile = buildDefaultProfile(user, userLevel);
        
        // Normalize BEFORE first save to ensure no validation errors
        normalizeProfileStrings(profile);
        
        // Save profile first to generate ID
        profile = profileRepository.save(profile);
        
        // Create user stats
        UserStats userStats = createUserStats(profile);
        profile.setUserStats(userStats);
        
        // Try to sync from FTES (this will normalize and save if FTES data is available)
        // If sync fails, we'll still have a profile with default values
        boolean ftesSyncSuccess = false;
        try {
            syncProfileFromFtes(profile, userId);
            // Check if sync actually happened by checking if profile was modified
            // Note: syncProfileFromFtes may save the profile internally
            ftesSyncSuccess = true;
            log.debug("FTES sync completed for userId: {}", userId);
        } catch (Exception e) {
            log.warn("FTES sync failed for userId: {}. Will try to populate profile from User entity or create empty profile. Error: {}", 
                    userId, e.getMessage());
            // If FTES sync fails, try to populate basic info from User entity if available
            // Note: User entity in SEHUB-backend doesn't have username/email fields,
            // but we can check if profile already has some info from previous sync attempts
            populateProfileFromUserIfEmpty(profile, user);
        }
        
        // Normalize again after sync (or if sync didn't run) to ensure all fields are normalized
        // This handles cases where sync didn't run or set invalid values
        normalizeProfileStrings(profile);
        
        // Final check: ensure fullName is valid before final save
        if (profile.getFullName() != null) {
            String finalFullName = profile.getFullName().trim();
            if (finalFullName.isEmpty() || finalFullName.length() < 2) {
                log.warn("FINAL CHECK in createProfileAndSyncFromFtes: FullName has length < 2, setting to null. Value: '{}' (length: {})", 
                        profile.getFullName(), finalFullName.length());
                profile.setFullName(null);
            } else if (!profile.getFullName().equals(finalFullName)) {
                profile.setFullName(finalFullName);
            }
        }
        
        // Final validation: ensure fullName is either null or has length >= 2
        if (profile.getFullName() != null && profile.getFullName().trim().length() < 2) {
            log.error("CRITICAL in createProfileAndSyncFromFtes: FullName still has length < 2! Setting to null. Value: '{}'", profile.getFullName());
            profile.setFullName(null);
        }
        
        // Save profile again after sync and normalize
        // This ensures profile is saved even if FTES sync failed
        // Note: syncProfileFromFtes may have already saved, but we save again to ensure normalization is persisted
        try {
            log.debug("About to save profile in createProfileAndSyncFromFtes. Profile ID: {}, fullName: '{}' (length: {}), FTES sync success: {}", 
                    profile.getId(),
                    profile.getFullName(),
                    profile.getFullName() != null ? profile.getFullName().length() : 0,
                    ftesSyncSuccess);
            Profile savedProfile = profileRepository.save(profile);
            log.info("Profile created successfully for userId: {} (FTES sync: {})", userId, ftesSyncSuccess ? "success" : "failed - using default values");
            return savedProfile;
        } catch (Exception e) {
            log.error("Failed to save profile in createProfileAndSyncFromFtes. Profile ID: {}, fullName: '{}' (length: {}), error: {}", 
                    profile.getId(),
                    profile.getFullName(),
                    profile.getFullName() != null ? profile.getFullName().length() : 0,
                    e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * Sync profile data from FTES system
     */
    private void syncProfileFromFtes(Profile profile, String userId) {
        try {
            String authToken = getCurrentAuthToken();
            if (authToken == null) {
                log.warn("Cannot get auth token, skipping FTES sync for userId: {}", userId);
                return;
            }
            
            FtesProfileResponse ftesProfile = ftesProfileService.getProfileFromFtes(userId, authToken);
            
            // Sync necessary fields from FTES
            if (ftesProfile != null) {
                // Sync fullName - only set if FTES has a valid name (length >= 2)
                // This prevents validation errors since @Size(min=2) requires at least 2 characters
                if (ftesProfile.getName() != null) {
                    String trimmedName = ftesProfile.getName().trim();
                    // Only set if trimmed length is >= 2, otherwise set to null
                    if (trimmedName.length() >= 2) {
                        profile.setFullName(trimmedName);
                    } else {
                        // If FTES returns empty string or length < 2, set to null
                        profile.setFullName(null);
                        log.debug("FTES returned invalid fullName (length: {}), setting to null for userId: {}", 
                                trimmedName.length(), userId);
                    }
                } else {
                    // If FTES returns null, keep existing value (or null if new profile)
                    // Don't change it here
                }
                
                // Sync dateOfBirth
                if (ftesProfile.getDateOfBirth() != null) {
                    Date dob = ftesProfile.getDateOfBirth();
                    profile.setDateOfBirth(dob.toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate());
                }
                
                // Sync major (from jobName in FTES)
                if (ftesProfile.getJobName() != null && !ftesProfile.getJobName().trim().isEmpty()) {
                    profile.setMajor(ftesProfile.getJobName());
                }
                
                // Sync username from Profile API
                if (ftesProfile.getUsername() != null && !ftesProfile.getUsername().trim().isEmpty()) {
                    profile.setUsername(ftesProfile.getUsername());
                } else {
                    // If Profile API doesn't have username, try to get from UserInfo API
                    try {
                        FtesUserInfoResponse userInfo = ftesProfileService.getUserInfoFromFtes(authToken);
                        if (userInfo != null && userInfo.getUsername() != null && !userInfo.getUsername().trim().isEmpty()) {
                            profile.setUsername(userInfo.getUsername());
                        }
                    } catch (Exception e) {
                        log.warn("Failed to get username from FTES UserInfo API for userId: {}. Error: {}", userId, e.getMessage());
                        // Continue without username - it's not critical
                    }
                }
                
                // Sync github (if available in social links or separate field)
                // Note: FTES might not have github directly, you may need to parse from social links
                
                // Sync web (from website or other fields)
                // Note: FTES has website field, but we're using 'web' field
                
                // Sync email if not set
                if (profile.getEmail() == null && ftesProfile.getEmail() != null) {
                    profile.setEmail(ftesProfile.getEmail());
                }
                
                // Sync avatar if not set
                if (profile.getAvtUrl() == null && ftesProfile.getAvatar() != null) {
                    profile.setAvtUrl(ftesProfile.getAvatar());
                }
                
                // Normalize empty strings to null before saving to avoid validation errors
                normalizeProfileStrings(profile);
                
                // Final safety check: ensure fullName is valid before saving
                // This is a double-check to prevent any edge cases
                if (profile.getFullName() != null && profile.getFullName().trim().length() < 2) {
                    log.warn("FullName has length < 2 in syncProfileFromFtes, setting to null. Value: '{}' (length: {})", 
                            profile.getFullName(), profile.getFullName().trim().length());
                    profile.setFullName(null);
                }
                
                // Save updated profile
                profileRepository.save(profile);
                log.debug("Successfully synced profile from FTES for userId: {}", userId);
            }
        } catch (Exception e) {
            log.warn("Failed to sync profile from FTES for userId: {}. Error: {}", userId, e.getMessage());
            // Don't throw exception, just log warning - profile will use default values
        }
    }
    
    /**
     * Populate profile with basic info from User entity when FTES sync fails
     * Note: User entity in SEHUB-backend doesn't have username/email fields,
     * so this method is a placeholder for future implementation (e.g., calling FunnyCodeEdu API)
     */
    private void populateProfileFromUserIfEmpty(Profile profile, User user) {
        // Currently, User entity doesn't have username/email fields in SEHUB-backend
        // In the future, we could:
        // 1. Call FunnyCodeEdu API to get user info: GET /api/users/{userId}
        // 2. Extract username/email from JWT token if available
        // 3. Query a shared database table if both systems use the same DB
        
        // For now, just log that we're creating an empty profile
        log.info("Profile will be created with default values. User entity doesn't contain username/email in SEHUB-backend.");
        
        // If profile doesn't have username/email set, they will remain null
        // User can update their profile later via the updateProfile endpoint
    }
    
    /**
     * Get current Authorization token from request
     */
    private String getCurrentAuthToken() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    return authHeader; // Return full "Bearer <token>" string
                }
            }
        } catch (Exception e) {
            log.warn("Failed to get auth token from request: {}", e.getMessage());
        }
        return null;
    }

    private Profile getProfileByCurrentUser() {
        String currentUserId = getCurrentUserId();
        return profileRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }

    private void validateUserForProfileCreation(User user) {
        String currentUserId = getCurrentUserId();
        String userId = user.getId();

        if (userId == null || !userId.equals(currentUserId)) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND);
        }

        if (profileRepository.existsByUserId(userId)) {
            throw new AppException(MessageCodeConstant.M004_DUPLICATE, MessageConstant.DUPLICATE);
        }
    }

    private String getCurrentUserId() {
        return JwtUtil.getCurrentUserId();
    }

    /**
     * Create default profile if not exists.
     * Extracted to avoid code duplication.
     */
    @Transactional
    private Profile createDefaultProfileIfNotExists(User user) {
        UserLevel userLevel = getDefaultUserLevel();
        Profile profile = buildDefaultProfile(user, userLevel);
        
        // Normalize empty strings to null before saving to avoid validation errors
        normalizeProfileStrings(profile);
        
        // Save profile first to generate ID
        profile = profileRepository.save(profile);
        
        // Create user stats with saved profile
        UserStats userStats = createUserStats(profile);
        
        // Set user stats to profile
        profile.setUserStats(userStats);
        
        return profile;
    }

    private Profile buildDefaultProfile(User user, UserLevel defaultUserLevel) {
        // Set fullName to null - user can set it later when they update their profile
        // This avoids validation errors for new users who haven't filled in their profile yet
        
        return Profile.builder()
                .avtUrl(DefaultProfileConstant.DEFAULT_AVATAR_URL)
                .fullName(null) // Null is allowed by validation, empty string is not
                .email(null) // Email will be set later by user if needed
                .gender(Gender.OTHER.toString())
                .isVerified(false)
                .isBlocked(false)
                .isActive(true)
                .level(defaultUserLevel)
                .user(user)
                .build();
    }

    private UserLevel getDefaultUserLevel() {
        return userLevelRepository.findByLevel(Level.COPPER.toString())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }

    private UserStats createUserStats(Profile profile) {
        CreateUserStatsRequest createUserStatsRequest = CreateUserStatsRequest.builder()
                .profile(profile)
                .build();
        return userStatsService.createUserStats(createUserStatsRequest);
    }
    
    /**
     * Enrich ProfileResponse with follow statistics.
     * Uses optimized single query to get all stats at once.
     */
    /**
     * Normalize empty strings to null to avoid validation errors
     * Empty strings will fail @Size(min=2) and @Pattern validation
     */
    private void normalizeProfileStrings(Profile profile) {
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
        
        if (profile.getUsername() != null && profile.getUsername().trim().isEmpty()) {
            profile.setUsername(null);
        } else if (profile.getUsername() != null) {
            profile.setUsername(profile.getUsername().trim());
        }
        
        if (profile.getMajor() != null && profile.getMajor().trim().isEmpty()) {
            profile.setMajor(null);
        } else if (profile.getMajor() != null) {
            profile.setMajor(profile.getMajor().trim());
        }
    }
    
    private void enrichWithFollowStats(ProfileResponse response, User user) {
        if (user == null) {
            return;
        }
        
        try {
            String currentUserId = getCurrentUserId();
            // Use optimized single query to get all follow stats
            var stats = followRepository.getFollowStats(user.getId(), currentUserId);
            response.setFollowerCount(stats.getFollowerCount());
            response.setFollowingCount(stats.getFollowingCount());
            response.setIsFollowing(stats.getIsFollowing());
        } catch (AppException e) {
            // If user not authenticated, use separate queries
            log.debug("User not authenticated, using separate queries for follow stats");
            long followerCount = followRepository.countByFollowing(user);
            long followingCount = followRepository.countByFollower(user);
            response.setFollowerCount(followerCount);
            response.setFollowingCount(followingCount);
            response.setIsFollowing(false);
        }
    }
}
