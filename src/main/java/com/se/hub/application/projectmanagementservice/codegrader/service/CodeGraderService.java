package com.se.hub.application.projectmanagementservice.codegrader.service;

import com.se.hub.application.projectmanagementservice.codegrader.dto.request.CodeGradingRequest;
import com.se.hub.application.projectmanagementservice.codegrader.dto.response.CodeGradingResponse;
import com.se.hub.application.projectmanagementservice.codegrader.dto.response.FileTreeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CodeGraderService {
    
    Mono<FileTreeResponse> cloneRepository(String repositoryUrl, String exerciseId, String userId);

    Mono<CodeGradingResponse> gradeCode(CodeGradingRequest request);

    Flux<String> gradeCodeStream(CodeGradingRequest request);
}
