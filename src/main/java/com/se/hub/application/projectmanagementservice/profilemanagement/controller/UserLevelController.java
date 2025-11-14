package com.se.hub.application.projectmanagementservice.profilemanagement.controller;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserLevelControllerConstants;
import com.se.hub.application.projectmanagementservice.profilemanagement.mapper.UserLevelMapper;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.UserLevelResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserLevelService;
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

@RequestMapping("/api/admin/user-level")
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = UserLevelControllerConstants.TAG_NAME, description = UserLevelControllerConstants.TAG_DESCRIPTION)
public class UserLevelController {
    UserLevelService userLevelService;
    UserLevelMapper userLevelMapper;

    @PostMapping
    @Operation(summary = UserLevelControllerConstants.CREATE_OPERATION_SUMMARY,
            description = UserLevelControllerConstants.CREATE_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = UserLevelControllerConstants.CREATE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = UserLevelControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "500", description = UserLevelControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<UserLevelResponse>> createUserLevel(@Valid @RequestBody CreateUserLevelRequest request) {
        GenericResponse<UserLevelResponse> response = GenericResponse.<UserLevelResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(userLevelMapper.toUserLevelResponse(userLevelService.createUserLevel(request)))
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = UserLevelControllerConstants.GET_ALL_OPERATION_SUMMARY,
            description = UserLevelControllerConstants.GET_ALL_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = UserLevelControllerConstants.GET_ALL_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = UserLevelControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "500", description = UserLevelControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<PagingResponse<UserLevelResponse>>> getAllUserLevels(PagingRequest pagingRequest) {
        PagingResponse<UserLevelResponse> data = userLevelService.getAllUserLevels(pagingRequest);

        GenericResponse<PagingResponse<UserLevelResponse>> response = GenericResponse.<PagingResponse<UserLevelResponse>>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userLevelId}")
    @Operation(summary = UserLevelControllerConstants.GET_BY_ID_OPERATION_SUMMARY,
            description = UserLevelControllerConstants.GET_BY_ID_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = UserLevelControllerConstants.GET_BY_ID_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = UserLevelControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = UserLevelControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<UserLevelResponse>> getUserLevelById(
            @Parameter(description = UserLevelControllerConstants.ID_PARAM_DESCRIPTION, required = true)
            @PathVariable String userLevelId) {
        UserLevelResponse data = userLevelService.getUserLevelById(userLevelId);

        GenericResponse<UserLevelResponse> response = GenericResponse.<UserLevelResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{userLevelId}")
    @Operation(summary = UserLevelControllerConstants.UPDATE_BY_ID_OPERATION_SUMMARY,
            description = UserLevelControllerConstants.UPDATE_BY_ID_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = UserLevelControllerConstants.UPDATE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "400", description = UserLevelControllerConstants.BAD_REQUEST_RESPONSE),
            @ApiResponse(responseCode = "404", description = UserLevelControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = UserLevelControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<UserLevelResponse>> updateUserLevel(
            @Parameter(description = UserLevelControllerConstants.ID_PARAM_DESCRIPTION, required = true)
            @PathVariable String userLevelId,
            @Valid @RequestBody UpdateUserLevelRequest request) {
        UserLevelResponse data = userLevelService.updateById(userLevelId, request);

        GenericResponse<UserLevelResponse> response = GenericResponse.<UserLevelResponse>builder()
                .message(MessageDTO.builder()
                        .messageCode(MessageCodeConstant.M001_SUCCESS)
                        .messageDetail(MessageConstant.SUCCESS)
                        .build())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{userLevelId}")
    @Operation(summary = UserLevelControllerConstants.DELETE_BY_ID_OPERATION_SUMMARY,
            description = UserLevelControllerConstants.DELETE_BY_LEVEL_OPERATION_DESCRIPTION)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = UserLevelControllerConstants.DELETE_SUCCESS_RESPONSE),
            @ApiResponse(responseCode = "404", description = UserLevelControllerConstants.NOT_FOUND_RESPONSE),
            @ApiResponse(responseCode = "500", description = UserLevelControllerConstants.INTERNAL_ERROR_RESPONSE)
    })
    public ResponseEntity<GenericResponse<String>> deleteUserLevelById(
            @Parameter(description = UserLevelControllerConstants.ID_PARAM_DESCRIPTION, required = true)
            @PathVariable String userLevelId) {
        userLevelService.deleteById(userLevelId);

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
