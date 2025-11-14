package com.se.hub.application.projectmanagementservice.chatmanagement.controller;

import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.request.SortRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.constant.ChatMessageCodeConstant;
import com.se.hub.application.projectmanagementservice.chatmanagement.constant.ChatMessageConstant;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.ConversationResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.MessageResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.service.ChatService;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserUtilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Validated
@Tag(name = "Chat Management", description = "APIs for managing chat conversations and messages")
public class ChatRestController {
    
    private final ChatService chatService;
    private final UserUtilService userUtilService;
    
    @GetMapping("/conversations")
    @Operation(summary = "Get conversations", description = "Retrieve paginated list of conversations for the current user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_200, description = ChatMessageConstant.CONVERSATIONS_RETRIEVED_SUCCESSFULLY),
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_400, description = "Invalid request parameters")
    })
    public ResponseEntity<GenericResponse<PagingResponse<ConversationResponse>>> getConversations(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be at least 1") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size cannot exceed 100") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction
    ) {
        String userId = userUtilService.getIdCurrentUser();
        
        SortRequest sortRequest = null;
        if (sortBy != null && direction != null) {
            sortRequest = SortRequest.builder()
                    .field(sortBy)
                    .direction(direction)
                    .build();
        }
        
        PagingRequest pagingRequest = new PagingRequest(page, size, sortRequest);
        PagingResponse<ConversationResponse> conversations = chatService.getConversations(userId, pagingRequest);
        
        return ResponseEntity.ok(GenericResponse.<PagingResponse<ConversationResponse>>builder()
            .message(MessageDTO.builder()
                .messageCode(ChatMessageCodeConstant.CONVERSATIONS_RETRIEVED)
                .messageDetail(ChatMessageConstant.CONVERSATIONS_RETRIEVED_SUCCESSFULLY)
                .build())
            .isSuccess(true)
            .data(conversations)
            .build());
    }
    
    @GetMapping("/conversations/{otherUserId}/messages")
    @Operation(summary = "Get messages", description = "Retrieve paginated list of messages in a conversation with another user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_200, description = ChatMessageConstant.MESSAGES_RETRIEVED_SUCCESSFULLY),
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_400, description = "Invalid request parameters"),
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_404, description = ChatMessageConstant.CONVERSATION_NOT_FOUND)
    })
    public ResponseEntity<GenericResponse<PagingResponse<MessageResponse>>> getMessages(
            @PathVariable String otherUserId,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be at least 1") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size cannot exceed 100") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction
    ) {
        String userId = userUtilService.getIdCurrentUser();
        
        SortRequest sortRequest = null;
        if (sortBy != null && direction != null) {
            sortRequest = SortRequest.builder()
                    .field(sortBy)
                    .direction(direction)
                    .build();
        }
        
        PagingRequest pagingRequest = new PagingRequest(page, size, sortRequest);
        PagingResponse<MessageResponse> messages = chatService.getMessages(userId, otherUserId, pagingRequest);
        
        return ResponseEntity.ok(GenericResponse.<PagingResponse<MessageResponse>>builder()
            .message(MessageDTO.builder()
                .messageCode(ChatMessageCodeConstant.MESSAGES_RETRIEVED)
                .messageDetail(ChatMessageConstant.MESSAGES_RETRIEVED_SUCCESSFULLY)
                .build())
            .isSuccess(true)
            .data(messages)
            .build());
    }
    
    @PutMapping("/conversations/{conversationId}/read")
    @Operation(summary = "Mark messages as read", description = "Mark all unread messages in a conversation as read")
    @ApiResponses(value = {
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_200, description = ChatMessageConstant.MESSAGES_MARKED_AS_READ),
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_400, description = "Invalid request"),
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_404, description = ChatMessageConstant.CONVERSATION_NOT_FOUND),
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_403, description = ChatMessageConstant.ACCESS_DENIED)
    })
    public ResponseEntity<GenericResponse<Void>> markAsRead(@PathVariable String conversationId) {
        String userId = userUtilService.getIdCurrentUser();
        chatService.markAsRead(userId, conversationId);
        
        return ResponseEntity.ok(GenericResponse.<Void>builder()
            .message(MessageDTO.builder()
                .messageCode(ChatMessageCodeConstant.MESSAGES_MARKED_AS_READ)
                .messageDetail(ChatMessageConstant.MESSAGES_MARKED_AS_READ)
                .build())
            .isSuccess(true)
            .build());
    }
    
    @GetMapping("/unread-count")
    @Operation(summary = "Get unread count", description = "Get total count of unread messages for the current user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = ChatMessageCodeConstant.RESPONSE_CODE_200, description = ChatMessageConstant.UNREAD_COUNT_RETRIEVED_SUCCESSFULLY)
    })
    public ResponseEntity<GenericResponse<Long>> getUnreadCount() {
        String userId = userUtilService.getIdCurrentUser();
        Long count = chatService.getUnreadCount(userId);
        
        return ResponseEntity.ok(GenericResponse.<Long>builder()
            .message(MessageDTO.builder()
                .messageCode(ChatMessageCodeConstant.UNREAD_COUNT_RETRIEVED)
                .messageDetail(ChatMessageConstant.UNREAD_COUNT_RETRIEVED_SUCCESSFULLY)
                .build())
            .isSuccess(true)
            .data(count)
            .build());
    }
}

