package com.se.hub.application.projectmanagementservice.codegrader.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderConstants;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderMessages;
import com.se.hub.application.projectmanagementservice.codegrader.dto.request.CodeGradingRequest;
import com.se.hub.application.projectmanagementservice.codegrader.dto.response.CodeGradingResponse;
import com.se.hub.application.projectmanagementservice.codegrader.dto.response.FileTreeResponse;
import com.se.hub.application.projectmanagementservice.codegrader.service.CodeGraderService;
import com.se.hub.application.projectmanagementservice.codegrader.service.ICodeGraderRateLimitService;
import com.se.hub.application.projectmanagementservice.codegrader.service.IRepositorySessionService;
import com.se.hub.application.projectmanagementservice.codegrader.utils.GitUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.net.UnknownHostException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodeGraderServiceImpl implements CodeGraderService {
    
    private final GitUtils gitUtils;
    private final IRepositorySessionService sessionService;
    private final ICodeGraderRateLimitService rateLimitService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient = WebClient.builder().build();
    
    @Value("${gemini.api.key}")
    private String geminiApiKey;
    
    @Value("${gemini.api.base-url}")
    private String geminiApiBaseUrl;
    
    @Value("${gemini.api.model}")
    private String geminiModel;
    
    @Override
    public Mono<FileTreeResponse> cloneRepository(String repositoryUrl, String exerciseId, String userId) {
        return Mono.fromCallable(() -> {
            String sessionUserKey = (userId != null && !userId.isBlank()) ? userId : ("temp-" + repositoryUrl.hashCode());
            rateLimitService.acquireSession(sessionUserKey);
            
            try {
                String repositoryPath = gitUtils.cloneRepositoryWithFallback(repositoryUrl, null, null);
                String sessionId = sessionService.createSession(repositoryUrl, repositoryPath);
                List<String> allFiles = gitUtils.getRepositoryFiles(repositoryPath);
                
                List<FileTreeResponse.FileTreeNode> fileNodes = allFiles.stream()
                        .map(filePath -> FileTreeResponse.FileTreeNode.builder()
                                .label(filePath.substring(filePath.lastIndexOf("/") + 1))
                                .value(filePath)
                                .isFile(true)
                                .extension(getFileExtension(filePath))
                                .build())
                        .collect(Collectors.toList());
                
                return FileTreeResponse.builder()
                        .sessionId(sessionId)
                        .repositoryUrl(repositoryUrl)
                        .fileTree(fileNodes)
                        .totalFiles(allFiles.size())
                        .supportedExtensions(CodeGraderConstants.SUPPORTED_EXTENSIONS)
                        .build();
                        
            } catch (Exception e) {
                throw new AppException(
                    CodeGraderMessages.CLONE_FAILED_CODE,
                    CodeGraderMessages.CLONE_FAILED_MESSAGE + ": " + e.getMessage()
                );
            } finally {
                try {
                    rateLimitService.releaseSession(sessionUserKey);
                } catch (Exception ex) {}
            }
        })
        .timeout(java.time.Duration.ofSeconds(CodeGraderConstants.CLONE_JOB_TIMEOUT_SECONDS))
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(response -> log.info("Repository cloned successfully"))
        .doOnError(e -> log.error("Failed to clone repository", e));
    }
    
    @Override
    public Mono<CodeGradingResponse> gradeCode(CodeGradingRequest request) {
        return Mono.fromCallable(() -> {
            log.info("Starting code grading for session: {}", request.getSessionId());
            
            try {
                IRepositorySessionService.SessionInfo session = sessionService.getSessionOrThrow(request.getSessionId());
                String repositoryPath = session.getRepositoryPath();
                
                List<String> fileContents = new ArrayList<>();
                for (String filePath : request.getSelectedFiles()) {
                    try {
                        String content = gitUtils.readFileContent(repositoryPath, filePath);
                        fileContents.add("File: " + filePath + "\n" + content);
                    } catch (Exception e) {
                        fileContents.add("File: " + filePath + "\n[ERROR - " + e.getMessage() + "]");
                    }
                }
                
                String prompt = buildGradingPrompt(fileContents, request);
                CodeGradingResponse response = callGeminiForGrading(request, prompt);
                
                return response;
                
            } catch (Exception e) {
                return createErrorGradingResponse(request, e.getMessage());
            }
        })
        .timeout(java.time.Duration.ofSeconds(CodeGraderConstants.GRADING_JOB_TIMEOUT_SECONDS))
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(response -> log.info("Code grading completed successfully"))
        .doOnError(e -> log.error("Failed to grade code", e));
    }
    
    @Override
    public Flux<String> gradeCodeStream(CodeGradingRequest request) {
        return Flux.defer(() -> {
            return Mono.fromCallable(() -> {
                try {
                    IRepositorySessionService.SessionInfo session = sessionService.getSessionOrThrow(request.getSessionId());
                    String repositoryPath = session.getRepositoryPath();
                    
                    List<String> fileContents = new ArrayList<>();
                    for (String filePath : request.getSelectedFiles()) {
                        try {
                            String content = gitUtils.readFileContent(repositoryPath, filePath);
                            fileContents.add("File: " + filePath + "\n" + content);
                        } catch (Exception e) {
                            fileContents.add("File: " + filePath + "\n[ERROR]");
                        }
                    }
                    
                    String prompt = buildGradingPrompt(fileContents, request);
                    String aiResponse = callGeminiAPI(prompt);
                    
                    return extractContentFromGeminiResponse(aiResponse);
                    
                } catch (Exception e) {
                    return "Error during streaming: " + e.getMessage();
                }
            })
            .timeout(java.time.Duration.ofSeconds(CodeGraderConstants.GRADING_JOB_TIMEOUT_SECONDS))
            .subscribeOn(Schedulers.boundedElastic());
        });
    }
    
    private String buildGradingPrompt(List<String> fileContents, CodeGradingRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Bạn là một chuyên gia đánh giá code. Hãy phân tích code sau và đánh giá theo các tiêu chí.\n\n");
        
        prompt.append("Code files:\n");
        prompt.append(String.join("\n\n", fileContents));
        prompt.append("\n\n");
        
        prompt.append("Tiêu chí đánh giá:\n");
        for (String criteria : request.getCriteriasList()) {
            prompt.append("- ").append(criteria).append("\n");
        }
        
        if (request.getProjectDescription() != null && !request.getProjectDescription().isBlank()) {
            prompt.append("\nMô tả dự án: ").append(request.getProjectDescription()).append("\n");
        }
        
        if (request.getQuestion() != null && !request.getQuestion().isBlank()) {
            prompt.append("\nĐề bài: ").append(request.getQuestion()).append("\n");
        }
        
        if (request.getExpectedOutput() != null && !request.getExpectedOutput().isBlank()) {
            prompt.append("\nOutput mong đợi: ").append(request.getExpectedOutput()).append("\n");
        }
        
        prompt.append("\nQUAN TRỌNG: Trả về CHỈ JSON thuần túy, không có markdown, không có text giải thích trước hay sau JSON.\n");
        prompt.append("Format JSON bắt buộc:\n");
        prompt.append("{\n");
        prompt.append("  \"criteriaEvaluations\": [\n");
        for (int i = 0; i < request.getCriteriasList().size(); i++) {
            String criteria = request.getCriteriasList().get(i);
            prompt.append("    {\n");
            prompt.append("      \"criteria\": \"").append(criteria.replace("\"", "\\\"")).append("\",\n");
            prompt.append("      \"rating\": 1-5,\n");
            prompt.append("      \"summary\": \"Mô tả đánh giá cho ").append(criteria.replace("\"", "\\\"")).append("\"\n");
            prompt.append("    }");
            if (i < request.getCriteriasList().size() - 1) {
                prompt.append(",");
            }
            prompt.append("\n");
        }
        prompt.append("  ],\n");
        prompt.append("  \"overallGrade\": \"A hoặc B hoặc C hoặc D hoặc F\"\n");
        prompt.append("}\n");
        prompt.append("\nLưu ý: Đảm bảo JSON hợp lệ, không có trailing comma, không có ký tự đặc biệt trong string.");
        
        return prompt.toString();
    }
    
    private CodeGradingResponse callGeminiForGrading(CodeGradingRequest request, String prompt) {
        try {
            String aiResponse = callGeminiAPI(prompt);
            String content = extractContentFromGeminiResponse(aiResponse);
            return parseAiResponseToCodeGradingResponse(request, content);
        } catch (Exception e) {
            return createErrorGradingResponse(request, e.getMessage());
        }
    }
    
    private String callGeminiAPI(String prompt) {
        Map<String, Object> requestBody = buildGeminiRequestBody(prompt);
        
        // Đảm bảo model name có format đúng: models/gemini-1.5-flash
        String modelPath = geminiModel.startsWith("models/") ? geminiModel : "models/" + geminiModel;
        
        // Đảm bảo base URL kết thúc đúng (không có trailing slash)
        String baseUrl = geminiApiBaseUrl.endsWith("/") ? geminiApiBaseUrl.substring(0, geminiApiBaseUrl.length() - 1) : geminiApiBaseUrl;
        
        String geminiUrl = baseUrl + "/" + modelPath + ":generateContent?key=" + geminiApiKey;
        
        log.info("Calling Gemini API with model: {}", geminiModel);
        log.info("Gemini API URL: {}", geminiUrl.replace(geminiApiKey, "***"));
        log.debug("Prompt length: {} characters", prompt.length());
        
        try {
            String response = webClient.post()
                    .uri(geminiUrl)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(
                        status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> clientResponse.bodyToMono(String.class)
                            .map(errorBody -> {
                                log.error("Lỗi: {} from POST {}", clientResponse.statusCode(), geminiUrl);
                                log.error("Error response: {}", errorBody);
                                return new RuntimeException("Gemini API Error: " + clientResponse.statusCode() + " - " + errorBody);
                            })
                    )
                    .bodyToMono(String.class)
                    .block();
            
            log.info("Gemini API call successful");
            return response;
        } catch (Exception e) {
            // Xử lý các loại lỗi network/DNS cụ thể
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            
            if (rootCause instanceof UnknownHostException) {
                String errorMsg = String.format(
                    "Lỗi DNS: Không thể phân giải domain 'generativelanguage.googleapis.com'. " +
                    "Nguyên nhân có thể: 1) Server không có kết nối internet, 2) DNS server không hoạt động, " +
                    "3) Firewall/Proxy chặn truy cập Google APIs. " +
                    "Chi tiết: %s", rootCause.getMessage()
                );
                log.error(errorMsg);
                throw new RuntimeException(errorMsg, e);
            } else if (rootCause instanceof ConnectException) {
                String errorMsg = String.format(
                    "Lỗi kết nối: Không thể kết nối đến 'generativelanguage.googleapis.com'. " +
                    "Nguyên nhân có thể: 1) Firewall chặn kết nối, 2) Proxy chưa được cấu hình, " +
                    "3) Server không có quyền truy cập internet. " +
                    "Chi tiết: %s", rootCause.getMessage()
                );
                log.error(errorMsg);
                throw new RuntimeException(errorMsg, e);
            } else if (rootCause instanceof SocketTimeoutException) {
                String errorMsg = String.format(
                    "Lỗi timeout: Kết nối đến Gemini API bị timeout. " +
                    "Nguyên nhân có thể: 1) Mạng chậm, 2) Firewall chặn, 3) API server quá tải. " +
                    "Chi tiết: %s", rootCause.getMessage()
                );
                log.error(errorMsg);
                throw new RuntimeException(errorMsg, e);
            } else {
                log.error("Exception calling Gemini API. Root cause: {} - {}", 
                    rootCause.getClass().getSimpleName(), rootCause.getMessage(), e);
                throw new RuntimeException(
                    String.format("Lỗi khi gọi Gemini API: %s - %s", 
                        rootCause.getClass().getSimpleName(), rootCause.getMessage()), e);
            }
        }
    }
    
    private Map<String, Object> buildGeminiRequestBody(String prompt) {
        Map<String, Object> part = Map.of("text", prompt);
        Map<String, Object> content = Map.of("parts", List.of(part));
        Map<String, Object> generationConfig = Map.of(
            "temperature", 0.3,
            "maxOutputTokens", 2048
        );
        
        return Map.of(
            "contents", List.of(content),
            "generationConfig", generationConfig
        );
    }
    
    private String extractContentFromGeminiResponse(String response) {
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode candidates = rootNode.get("candidates");
            
            if (candidates != null && candidates.isArray() && candidates.size() > 0) {
                JsonNode firstCandidate = candidates.get(0);
                JsonNode content = firstCandidate.get("content");
                if (content != null) {
                    JsonNode parts = content.get("parts");
                    if (parts != null && parts.isArray() && parts.size() > 0) {
                        JsonNode firstPart = parts.get(0);
                        JsonNode text = firstPart.get("text");
                        if (text != null) {
                            return text.asText();
                        }
                    }
                }
            }
            
            return response;
        } catch (Exception e) {
            return response;
        }
    }
    
    private CodeGradingResponse parseAiResponseToCodeGradingResponse(CodeGradingRequest request, String aiResponse) {
        try {
            String cleanedResponse = extractJsonFromResponse(aiResponse);
            
            // Log cleaned response for debugging (limit length to avoid huge logs)
            if (cleanedResponse.length() > 1000) {
                log.debug("Cleaned response (first 1000 chars): {}", cleanedResponse.substring(0, 1000));
            } else {
                log.debug("Cleaned response: {}", cleanedResponse);
            }
            
            JsonNode rootNode = objectMapper.readTree(cleanedResponse);
            
            List<CodeGradingResponse.CriteriaEvaluation> criteriaEvaluations = new ArrayList<>();
            JsonNode criteriaArray = rootNode.get("criteriaEvaluations");
            
            if (criteriaArray != null && criteriaArray.isArray()) {
                for (JsonNode criteriaNode : criteriaArray) {
                    String criteria = criteriaNode.has("criteria") ? criteriaNode.get("criteria").asText() : "Unknown";
                    int rating = criteriaNode.has("rating") ? criteriaNode.get("rating").asInt() : 3;
                    String summary = criteriaNode.has("summary") ? criteriaNode.get("summary").asText() : "No summary provided";
                    
                    CodeGradingResponse.CriteriaEvaluation evaluation = CodeGradingResponse.CriteriaEvaluation.builder()
                            .criteria(criteria)
                            .rating(rating)
                            .summary(summary)
                            .build();
                    criteriaEvaluations.add(evaluation);
                }
            }
            
            // If no criteria evaluations found, create default ones based on request criteria
            if (criteriaEvaluations.isEmpty() && request.getCriteriasList() != null) {
                log.warn("No criteria evaluations found in response, creating default evaluations");
                for (String criteria : request.getCriteriasList()) {
                    criteriaEvaluations.add(CodeGradingResponse.CriteriaEvaluation.builder()
                            .criteria(criteria)
                            .rating(3)
                            .summary("Evaluation not available")
                            .build());
                }
            }
            
            String overallGrade = rootNode.has("overallGrade") ? rootNode.get("overallGrade").asText() : "B";
            
            CodeGradingResponse.GradingMetadata metadata = CodeGradingResponse.GradingMetadata.builder()
                    .totalFiles(request.getSelectedFiles().size())
                    .totalCriteria(request.getCriteriasList() != null ? request.getCriteriasList().size() : 0)
                    .gradingEngine("Gemini via WebClient")
                    .hadStreaming(false)
                    .build();
            
            return CodeGradingResponse.builder()
                    .repositoryUrl("Session: " + request.getSessionId())
                    .selectedFiles(request.getSelectedFiles())
                    .criteriaEvaluations(criteriaEvaluations)
                    .overallGrade(overallGrade)
                    .timestamp(LocalDateTime.now())
                    .model(geminiModel)
                    .metadata(metadata)
                    .build();
                    
        } catch (Exception e) {
            log.error("Failed to parse AI response. Raw response: {}", aiResponse != null && aiResponse.length() > 500 
                    ? aiResponse.substring(0, 500) + "..." : aiResponse, e);
            return createErrorGradingResponse(request, "Failed to parse AI response: " + e.getMessage());
        }
    }
    
    private String extractJsonFromResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return "{}";
        }
        
        String cleaned = response.trim();
        
        // Remove markdown code blocks
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        
        cleaned = cleaned.trim();
        
        // Try to extract JSON object from response if it contains text before/after JSON
        int firstBrace = cleaned.indexOf('{');
        int lastBrace = cleaned.lastIndexOf('}');
        
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            cleaned = cleaned.substring(firstBrace, lastBrace + 1);
        }
        
        // Remove any trailing commas before closing braces
        cleaned = cleaned.replaceAll(",\\s*}", "}");
        cleaned = cleaned.replaceAll(",\\s*]", "]");
        
        return cleaned.trim();
    }
    
    private CodeGradingResponse createErrorGradingResponse(CodeGradingRequest request, String errorMessage) {
        List<CodeGradingResponse.CriteriaEvaluation> errorEvaluations = new ArrayList<>();
        errorEvaluations.add(CodeGradingResponse.CriteriaEvaluation.builder()
                .criteria("ERROR")
                .rating(0)
                .summary("Lỗi: " + errorMessage)
                .build());
        
        return CodeGradingResponse.builder()
                .repositoryUrl("Session: " + request.getSessionId())
                .selectedFiles(request.getSelectedFiles())
                .criteriaEvaluations(errorEvaluations)
                .overallGrade("F")
                .timestamp(LocalDateTime.now())
                .model(geminiModel)
                .build();
    }
    
    private String getFileExtension(String filePath) {
        int lastDotIndex = filePath.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filePath.length() - 1) {
            return filePath.substring(lastDotIndex + 1);
        }
        return "";
    }
}
