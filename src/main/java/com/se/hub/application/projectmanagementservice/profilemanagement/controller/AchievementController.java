package com.se.hub.application.projectmanagementservice.profilemanagement.controller;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.AchievementControllerConstants;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.AchievementResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.AchievementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/admin/achievements")
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = AchievementControllerConstants.TAG_NAME, description = AchievementControllerConstants.TAG_DESCRIPTION)
public class AchievementController {
    AchievementService achievementService;

    @PostMapping
    @Operation(summary = AchievementControllerConstants.CREATE_OPERATION_SUMMARY, description = AchievementControllerConstants.CREATE_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = AchievementControllerConstants.CREATE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = AchievementControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "500", description = AchievementControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<AchievementResponse>> createAchievement(@Valid @RequestBody CreateAchievementRequest request) {
        AchievementResponse data = achievementService.createAchievement(request);

        GenericResponse<AchievementResponse> response = GenericResponse.<AchievementResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = AchievementControllerConstants.GET_ALL_OPERATION_SUMMARY, description = AchievementControllerConstants.GET_ALL_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = AchievementControllerConstants.GET_ALL_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = AchievementControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "500", description = AchievementControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<PagingResponse<AchievementResponse>>> getAllAchievements(PagingRequest pagingRequest) {
        PagingResponse<AchievementResponse> data = achievementService.getAllAchievements(pagingRequest);

        GenericResponse<PagingResponse<AchievementResponse>> response = GenericResponse.<PagingResponse<AchievementResponse>>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{achievementId}")
    @Operation(summary = AchievementControllerConstants.GET_BY_ID_OPERATION_SUMMARY, description = AchievementControllerConstants.GET_BY_ID_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = AchievementControllerConstants.GET_BY_ID_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = AchievementControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = AchievementControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<AchievementResponse>> getAchievementById(
            @Parameter(description = AchievementControllerConstants.ID_PARAM_DESCRIPTION, required = true)
            @PathVariable String achievementId) {
        AchievementResponse data = achievementService.getAchievementById(achievementId);

        GenericResponse<AchievementResponse> response = GenericResponse.<AchievementResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{achievementId}")
    @Operation(summary = AchievementControllerConstants.UPDATE_BY_ID_OPERATION_SUMMARY, description = AchievementControllerConstants.UPDATE_BY_ID_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = AchievementControllerConstants.UPDATE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = AchievementControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "404", description = AchievementControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = AchievementControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<AchievementResponse>> updateAchievementById(
            @Parameter(description = AchievementControllerConstants.ID_PARAM_DESCRIPTION, required = true)
            @PathVariable String achievementId,
            @Valid @RequestBody UpdateAchievementRequest request) {
        AchievementResponse data = achievementService.updateById(achievementId, request);

        GenericResponse<AchievementResponse> response = GenericResponse.<AchievementResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/type/{achievementType}")
    @Operation(summary = AchievementControllerConstants.UPDATE_BY_TYPE_OPERATION_SUMMARY, description = AchievementControllerConstants.UPDATE_BY_TYPE_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = AchievementControllerConstants.UPDATE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = AchievementControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "404", description = AchievementControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = AchievementControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<AchievementResponse>> updateAchievementByType(
            @Parameter(description = AchievementControllerConstants.TYPE_PARAM_DESCRIPTION, required = true)
            @PathVariable String achievementType,
            @Valid @RequestBody UpdateAchievementRequest request) {
        AchievementResponse data = achievementService.updateByAchievementType(achievementType, request);

        GenericResponse<AchievementResponse> response = GenericResponse.<AchievementResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{achievementId}")
    @Operation(summary = AchievementControllerConstants.DELETE_BY_ID_OPERATION_SUMMARY, description = AchievementControllerConstants.DELETE_BY_ID_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = AchievementControllerConstants.DELETE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = AchievementControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = AchievementControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<String>> deleteAchievementById(
            @Parameter(description = AchievementControllerConstants.ID_PARAM_DESCRIPTION, required = true)
            @PathVariable String achievementId) {
        achievementService.deleteById(achievementId);

        GenericResponse<String> response = GenericResponse.<String>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(MessageConstant.DELETE_DATA_SUCCESS)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/type/{achievementType}")
    @Operation(summary = AchievementControllerConstants.DELETE_BY_TYPE_OPERATION_SUMMARY,
            description = AchievementControllerConstants.DELETE_BY_TYPE_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = AchievementControllerConstants.DELETE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = AchievementControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = AchievementControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<String>> deleteAchievementByType(
            @Parameter(description = AchievementControllerConstants.TYPE_PARAM_DESCRIPTION, required = true)
            @PathVariable String achievementType) {
        achievementService.deleteByAchievementType(achievementType);

        GenericResponse<String> response = GenericResponse.<String>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(MessageConstant.DELETE_DATA_SUCCESS)
                .build();

        return ResponseEntity.ok(response);
    }
}