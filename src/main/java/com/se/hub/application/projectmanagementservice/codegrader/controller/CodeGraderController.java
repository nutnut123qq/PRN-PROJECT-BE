package com.se.hub.application.projectmanagementservice.codegrader.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderMessages;
import com.se.hub.application.projectmanagementservice.codegrader.dto.request.CodeGradingRequest;
import com.se.hub.application.projectmanagementservice.codegrader.dto.response.CodeGradingResponse;
import com.se.hub.application.projectmanagementservice.codegrader.dto.response.FileTreeResponse;
import com.se.hub.application.projectmanagementservice.codegrader.service.CodeGraderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/code-grader")
@RequiredArgsConstructor
@Tag(name = "Code Grader", description = "AI Code Grading Management APIs")
public class CodeGraderController {
    
    private final CodeGraderService codeGraderService;
 
    @Operation(summary = "Clone Repository & Get File Tree", description = "Clone repository và trả về cây thư mục + session ID")
    @PostMapping("/clone-repository")
    public Mono<GenericResponse<FileTreeResponse>> cloneRepository(
            @RequestParam String repositoryUrl,
            @RequestParam String exerciseId,
            @RequestParam(required = false) String userId) {
        return codeGraderService.cloneRepository(repositoryUrl, exerciseId, userId)
                .map(response -> GenericResponse.<FileTreeResponse>builder()
                        .isSuccess(true)
                        .message(MessageDTO.builder()
                                .messageCode(CodeGraderMessages.CLONE_SUCCESS_CODE)
                                .messageDetail(CodeGraderMessages.CLONE_SUCCESS_MESSAGE)
                                .build())
                        .data(response)
                        .build());
    }
    
    @Operation(summary = "Grade Code", description = "Đánh giá code theo các tiêu chí")
    @PostMapping("/grade-code")
    public Mono<GenericResponse<CodeGradingResponse>> gradeCode(@Valid @RequestBody CodeGradingRequest request) {
        return codeGraderService.gradeCode(request)
                .map(response -> GenericResponse.<CodeGradingResponse>builder()
                        .isSuccess(true)
                        .message(MessageDTO.builder()
                                .messageCode(CodeGraderMessages.GRADE_SUCCESS_CODE)
                                .messageDetail(CodeGraderMessages.GRADE_SUCCESS_MESSAGE)
                                .build())
                        .data(response)
                        .build());
    }
    
    @Operation(summary = "Grade Code (Streaming)", description = "Đánh giá code với streaming response")
    @PostMapping(value = "/grade-code-stream", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> gradeCodeStream(@Valid @RequestBody CodeGradingRequest request) {
        return codeGraderService.gradeCodeStream(request);
    }
    
    @GetMapping("/health")
    @Operation(summary = "Health Check", description = "Kiểm tra trạng thái Code Grader service")
    public GenericResponse<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "HEALTHY");
        health.put("service", "Code Grader");
        health.put("timestamp", LocalDateTime.now());
        
        return GenericResponse.<Map<String, Object>>builder()
                .isSuccess(true)
                .message(null)
                .data(health)
                .build();
    }
}
