package com.se.hub.application.common.dto;

import com.se.hub.application.common.enumeration.ErrorCode;

import java.time.Instant;
import java.util.List;

public class ApiError {
    private final ErrorCode code;
    private final String message;
    private final List<String> details;
    private final Instant timestamp;
    private final String path;

    public ApiError(ErrorCode code, String message, List<String> details, String path) {
        this.code = code;
        this.message = message;
        this.details = details;
        this.path = path;
        this.timestamp = Instant.now();
    }

    public ErrorCode getCode() { return code; }
    public String getMessage() { return message; }
    public List<String> getDetails() { return details; }
    public Instant getTimestamp() { return timestamp; }
    public String getPath() { return path; }
}


