package com.se.hub.application.projectmanagementservice.interactionmanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.projectmanagementservice.interactionmanagement.constant.InteractionMessageCodeConstant;
import com.se.hub.application.projectmanagementservice.interactionmanagement.constant.InteractionMessageConstant;
import com.se.hub.application.projectmanagementservice.interactionmanagement.dto.response.ReactionToggleResult;
import com.se.hub.application.projectmanagementservice.interactionmanagement.enumration.ReactionType;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.ReactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Reaction Management Controller
 * Provides APIs for managing reactions (likes, etc.) on comments, blogs, documents, and exams
 * 
 * Virtual Thread Best Practice: All endpoints run on virtual threads automatically
 * via Spring Boot global configuration. Methods return ResponseEntity directly
 * instead of CompletableFuture, making the code simpler and more performant.
 */
@RestController
@RequestMapping("/api/reactions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
@Tag(name = "Reaction Management", description = "APIs for managing reactions (likes, etc.) on comments, blogs, documents, and exams")
public class ReactionController {
    
    ReactionService reactionService;
    
    @PostMapping("/{targetType}/{targetId}")
    @Operation(summary = "Toggle reaction", 
               description = "Toggle a reaction (like/unlike) on a target. Target types: COMMENT, BLOG, DOCUMENT, FINAL_QUESTION, PRACTICAL_QUESTION")
    @ApiResponses(value = {
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_200, description = "Reaction toggled successfully"),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_400, description = InteractionMessageConstant.INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<GenericResponse<Map<String, Object>>> toggleReaction(
            @Parameter(description = "Target type (COMMENT, BLOG, DOCUMENT, FINAL_QUESTION, PRACTICAL_QUESTION)", required = true)
            @PathVariable 
            @NotBlank(message = "Target type is required")
            @Pattern(regexp = "BLOG|EXAM|PRACTICAL_EXAM|DOCUMENT|COMMENT|FINAL_QUESTION|PRACTICAL_QUESTION", 
                     message = "Target type must be one of: BLOG, EXAM, PRACTICAL_EXAM, DOCUMENT, COMMENT, FINAL_QUESTION, PRACTICAL_QUESTION")
            String targetType,
            
            @Parameter(description = "Target ID", required = true)
            @PathVariable 
            @NotBlank(message = "Target ID is required")
            String targetId,
            
            @Parameter(description = "Reaction type (default: LIKE)", required = false)
            @RequestParam(defaultValue = "LIKE") ReactionType reactionType) {
        
        // Use optimized method that returns both toggle result and count in one operation
        ReactionToggleResult result = reactionService.toggleReactionWithCount(targetType, targetId, reactionType);
        
        Map<String, Object> data = new HashMap<>();
        data.put("isReacted", result.isAdded());
        data.put("likeCount", result.getCount());
        data.put("reactionType", reactionType);
        
        GenericResponse<Map<String, Object>> response = GenericResponse.<Map<String, Object>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(InteractionMessageCodeConstant.REACTION_TOGGLED)
                        .messageDetail(result.isAdded() ? InteractionMessageConstant.REACTION_ADDED : InteractionMessageConstant.REACTION_REMOVED)
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{targetType}/{targetId}/count")
    @Operation(summary = "Get reaction count", description = "Get the number of reactions for a target")
    @ApiResponses(value = {
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_200, description = InteractionMessageConstant.REACTION_COUNT_RETRIEVED_SUCCESSFULLY),
            @ApiResponse(responseCode = InteractionMessageCodeConstant.RESPONSE_CODE_400, description = InteractionMessageConstant.INVALID_REQUEST_PARAMETERS),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<GenericResponse<Map<String, Object>>> getReactionCount(
            @Parameter(description = "Target type", required = true)
            @PathVariable 
            @NotBlank(message = "Target type is required")
            @Pattern(regexp = "BLOG|EXAM|PRACTICAL_EXAM|DOCUMENT|COMMENT|FINAL_QUESTION|PRACTICAL_QUESTION", 
                     message = "Target type must be one of: BLOG, EXAM, PRACTICAL_EXAM, DOCUMENT, COMMENT, FINAL_QUESTION, PRACTICAL_QUESTION")
            String targetType,
            
            @Parameter(description = "Target ID", required = true)
            @PathVariable 
            @NotBlank(message = "Target ID is required")
            String targetId,
            
            @Parameter(description = "Reaction type (default: LIKE)", required = false)
            @RequestParam(defaultValue = "LIKE") ReactionType reactionType) {
        
        long count = reactionService.getReactionCount(targetType, targetId, reactionType);
        boolean hasReacted = reactionService.hasUserReacted(targetType, targetId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        data.put("hasUserReacted", hasReacted);
        data.put("reactionType", reactionType);
        
        GenericResponse<Map<String, Object>> response = GenericResponse.<Map<String, Object>>builder()
                .isSuccess(true)
                .message(MessageDTO.builder()
                        .messageCode(InteractionMessageCodeConstant.REACTION_COUNT_RETRIEVED)
                        .messageDetail(InteractionMessageConstant.REACTION_COUNT_RETRIEVED_SUCCESSFULLY)
                        .build())
                .data(data)
                .build();
        
        return ResponseEntity.ok(response);
    }
}
