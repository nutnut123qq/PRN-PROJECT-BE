package com.se.hub.application.projectmanagementservice.usermanagement.controller;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.UserConstant;
import com.se.hub.application.projectmanagementservice.usermanagement.dto.response.UserInfoResponse;
import com.se.hub.application.projectmanagementservice.usermanagement.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/token")
@RequiredArgsConstructor
public class TokenController {
    
    private final TokenService tokenService;
    
    @GetMapping("/my-info")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<GenericResponse<UserInfoResponse>> getMyInfo() {
        try {
            UserInfoResponse response = tokenService.getCurrentUserInfo();
            GenericResponse<UserInfoResponse> genericResponse = GenericResponse.<UserInfoResponse>builder()
                    .message(MessageDTO.builder()
                            .messageCode(UserConstant.USER_INFO_RETRIEVED_SUCCESS_CODE)
                            .messageDetail(UserConstant.USER_INFO_RETRIEVED_SUCCESS)
                            .build())
                    .isSuccess(true)
                    .data(response)
                    .build();
            return ResponseEntity.ok(genericResponse);
        } catch (AppException ex) {
            GenericResponse<UserInfoResponse> genericResponse = GenericResponse.<UserInfoResponse>builder()
                    .message(MessageDTO.builder()
                            .messageCode(ex.getMessageCode())
                            .messageDetail(ex.getMessage())
                            .build())
                    .isSuccess(false)
                    .build();
            return ResponseEntity.badRequest().body(genericResponse);
        } catch (Exception ex) {
            GenericResponse<UserInfoResponse> genericResponse = GenericResponse.<UserInfoResponse>builder()
                    .message(MessageDTO.builder()
                            .messageCode(MessageCodeConstant.M009_INTERNAL_SERVER_ERROR)
                            .messageDetail(MessageConstant.INTERNAL_SERVER_ERROR)
                            .build())
                    .isSuccess(false)
                    .build();
            return ResponseEntity.status(500).body(genericResponse);
        }
    }
}
