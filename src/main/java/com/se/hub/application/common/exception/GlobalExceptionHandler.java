package com.se.hub.application.common.exception;

import com.se.hub.application.common.constant.MessageConstants;
import com.se.hub.application.common.dto.ApiError;
import com.se.hub.application.common.enumeration.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> onBusiness(BusinessException ex, HttpServletRequest request) {
        log.warn("[GlobalExceptionHandler.onBusiness] - {}", ex.getMessage());
        ApiError body = new ApiError(ex.getCode(), ex.getMessage(), List.of(), request.getRequestURI());
        HttpStatus status = HttpStatus.BAD_REQUEST;
        if (ex.getCode() == ErrorCode.ACCESS_DENIED) status = HttpStatus.FORBIDDEN;
        if (ex.getCode() == ErrorCode.RESOURCE_NOT_FOUND || ex.getCode() == ErrorCode.USER_NOT_FOUND) status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> onValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.toList());
        ApiError body = new ApiError(ErrorCode.INVALID_INPUT, MessageConstants.VALIDATION_FAILED, details, request.getRequestURI());
        log.warn("[GlobalExceptionHandler.onValidation] - {}", details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> onUnexpected(Exception ex, HttpServletRequest request) {
        log.error("[GlobalExceptionHandler.onUnexpected] - {}", ex.getMessage(), ex);
        ApiError body = new ApiError(ErrorCode.INTERNAL_ERROR, "Unexpected error", List.of(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private String formatFieldError(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }
}


