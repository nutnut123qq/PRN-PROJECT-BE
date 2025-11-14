package com.se.hub.application.projectmanagementservice.profilemanagement.controller;

import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.controller.BaseController;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.ProfileControllerConstants;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateDefaultProfileRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateProfileRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FollowStatsResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ProfileResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.FollowService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/profile")
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
@Slf4j
@Tag(name = ProfileControllerConstants.TAG_NAME, description = ProfileControllerConstants.TAG_DESCRIPTION)
public class ProfileController extends BaseController {
    ProfileService profileService;
    FollowService followService;

    @PostMapping("/default")
    @Operation(summary = ProfileControllerConstants.CREATE_DEFAULT_OPERATION_SUMMARY, description = ProfileControllerConstants.CREATE_DEFAULT_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = ProfileControllerConstants.CREATE_DEFAULT_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = ProfileControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<String>> createDefaultProfile(@Valid @RequestBody CreateDefaultProfileRequest request) {
        log.info("Creating default profile for userId: {}", request.getUserId());
        profileService.createDefaultProfile(request);
        log.info("Default profile created successfully for userId: {}", request.getUserId());
        return success(MessageConstant.CREATE_DATA_SUCCESS);
    }

    @PutMapping
    @Operation(summary = ProfileControllerConstants.UPDATE_OPERATION_SUMMARY, description = ProfileControllerConstants.UPDATE_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = ProfileControllerConstants.UPDATE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = ProfileControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<ProfileResponse>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        log.info("Updating profile");
        ProfileResponse data = profileService.updateProfile(request);
        log.debug("Profile updated successfully");
        return success(data);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    @Operation(summary = ProfileControllerConstants.GET_ALL_OPERATION_SUMMARY, description = ProfileControllerConstants.GET_ALL_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = ProfileControllerConstants.GET_ALL_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "403", description = "Forbidden - Authentication required"),
            @ApiResponse(responseCode = "400", description = ProfileControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<PagingResponse<ProfileResponse>>> getAllProfiles(PagingRequest pagingRequest) {
        log.debug("Getting all profiles with paging: page={}, size={}", pagingRequest.getPage(), pagingRequest.getSize());
        PagingResponse<ProfileResponse> data = profileService.getAllProfiles(pagingRequest);
        return success(data);
    }

    @GetMapping("/my-profile")
    @Operation(summary = ProfileControllerConstants.GET_MY_PROFILE_OPERATION_SUMMARY, description = ProfileControllerConstants.GET_MY_PROFILE_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = ProfileControllerConstants.GET_MY_PROFILE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<ProfileResponse>> getMyProfile() {
        log.debug("Getting current user's profile");
        ProfileResponse data = profileService.getMyProfile();
        return success(data);
    }

    @GetMapping("/{profileId}")
    @Operation(summary = ProfileControllerConstants.GET_BY_PROFILE_ID_OPERATION_SUMMARY, description = ProfileControllerConstants.GET_BY_PROFILE_ID_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = ProfileControllerConstants.GET_BY_PROFILE_ID_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<ProfileResponse>> getDetailProfileByProfileId(
            @Parameter(description = ProfileControllerConstants.PROFILE_ID_PARAM_DESCRIPTION, required = true)
            @PathVariable @NotBlank(message = "Profile ID cannot be blank") String profileId) {
        log.debug("Getting profile by profileId: {}", profileId);
        ProfileResponse data = profileService.getDetailProfileByProfileId(profileId);
        return success(data);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = ProfileControllerConstants.GET_BY_USER_ID_OPERATION_SUMMARY, description = ProfileControllerConstants.GET_BY_USER_ID_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = ProfileControllerConstants.GET_BY_USER_ID_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<ProfileResponse>> getDetailProfileByUserId(
            @Parameter(description = ProfileControllerConstants.USER_ID_PARAM_DESCRIPTION, required = true)
            @PathVariable @NotBlank(message = "User ID cannot be blank") String userId) {
        log.debug("Getting profile by userId: {}", userId);
        ProfileResponse data = profileService.getDetailProfileByUserId(userId);
        return success(data);
    }

    @PostMapping("/follow/{userId}")
    @Operation(summary = "Follow một user", description = "Theo dõi một user khác")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Follow thành công"),
            @ApiResponse(responseCode = "400", description = ProfileControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<String>> followUser(
            @Parameter(description = "ID của user muốn follow", required = true)
            @PathVariable @NotBlank(message = "User ID cannot be blank") String userId) {
        log.info("Following user: {}", userId);
        followService.followUser(userId);
        log.info("Successfully followed user: {}", userId);
        return success("Follow thành công");
    }

    @DeleteMapping("/unfollow/{userId}")
    @Operation(summary = "Unfollow một user", description = "Ngừng theo dõi một user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Unfollow thành công"),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<String>> unfollowUser(
            @Parameter(description = "ID của user muốn unfollow", required = true)
            @PathVariable @NotBlank(message = "User ID cannot be blank") String userId) {
        log.info("Unfollowing user: {}", userId);
        followService.unfollowUser(userId);
        log.info("Successfully unfollowed user: {}", userId);
        return success("Unfollow thành công");
    }

    @GetMapping("/followers/{userId}")
    @Operation(summary = "Lấy danh sách followers", description = "Lấy danh sách những người đang follow user này")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách followers thành công"),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<List<ProfileResponse>>> getFollowers(
            @Parameter(description = "ID của user", required = true)
            @PathVariable @NotBlank(message = "User ID cannot be blank") String userId) {
        log.debug("Getting followers for user: {}", userId);
        List<ProfileResponse> followers = followService.getFollowers(userId);
        return success(followers);
    }

    @GetMapping("/following/{userId}")
    @Operation(summary = "Lấy danh sách following", description = "Lấy danh sách những người mà user này đang follow")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách following thành công"),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<List<ProfileResponse>>> getFollowing(
            @Parameter(description = "ID của user", required = true)
            @PathVariable @NotBlank(message = "User ID cannot be blank") String userId) {
        log.debug("Getting following for user: {}", userId);
        List<ProfileResponse> following = followService.getFollowing(userId);
        return success(following);
    }

    @GetMapping("/follow-stats/{userId}")
    @Operation(summary = "Lấy thống kê follow", description = "Lấy số lượng followers và following của user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thống kê thành công"),
            @ApiResponse(responseCode = "404", description = ProfileControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = ProfileControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<FollowStatsResponse>> getFollowStats(
            @Parameter(description = "ID của user", required = true)
            @PathVariable @NotBlank(message = "User ID cannot be blank") String userId) {
        log.debug("Getting follow stats for user: {}", userId);
        FollowStatsResponse stats = followService.getFollowStats(userId);
        return success(stats);
    }

}
