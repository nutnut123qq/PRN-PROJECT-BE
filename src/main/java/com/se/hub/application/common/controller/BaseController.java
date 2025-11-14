package com.se.hub.application.common.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import org.springframework.http.ResponseEntity;

/**
 * Base controller providing common response building methods.
 * All controllers should extend this class to maintain consistency.
 */
public abstract class BaseController {
    
    /**
     * Build success response with custom message
     */
    protected <T> ResponseEntity<GenericResponse<T>> success(T data, MessageDTO message) {
        return ResponseEntity.ok(GenericResponse.<T>builder()
                .isSuccess(true)
                .message(message)
                .data(data)
                .build());
    }
    
    /**
     * Build success response with default success message
     */
    protected <T> ResponseEntity<GenericResponse<T>> success(T data) {
        return success(data, MessageDTO.builder()
                .messageCode(MessageCodeConstant.M001_SUCCESS)
                .messageDetail(MessageConstant.SUCCESS)
                .build());
    }
    
    /**
     * Build success response with custom message code and detail
     */
    protected <T> ResponseEntity<GenericResponse<T>> success(T data, String messageCode, String messageDetail) {
        return success(data, MessageDTO.builder()
                .messageCode(messageCode)
                .messageDetail(messageDetail)
                .build());
    }
}

