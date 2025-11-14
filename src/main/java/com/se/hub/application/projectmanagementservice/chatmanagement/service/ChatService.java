package com.se.hub.application.projectmanagementservice.chatmanagement.service;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.request.SendMessageRequest;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.ConversationResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.MessageResponse;

/**
 * Service interface for Chat Management operations
 */
public interface ChatService {
    
    /**
     * Send a message to another user
     * 
     * @param senderId The ID of the user sending the message
     * @param request The message request containing receiver ID and content
     * @return MessageResponse containing the sent message details
     */
    MessageResponse sendMessage(String senderId, SendMessageRequest request);
    
    /**
     * Get paginated list of conversations for a user
     * 
     * @param userId The ID of the user
     * @param pagingRequest Pagination request with page, size, and sorting
     * @return PagingResponse containing list of conversations
     */
    PagingResponse<ConversationResponse> getConversations(String userId, PagingRequest pagingRequest);
    
    /**
     * Get paginated list of messages in a conversation between two users
     * 
     * @param userId The ID of the current user
     * @param otherUserId The ID of the other user in the conversation
     * @param pagingRequest Pagination request with page, size, and sorting
     * @return PagingResponse containing list of messages
     */
    PagingResponse<MessageResponse> getMessages(String userId, String otherUserId, PagingRequest pagingRequest);
    
    /**
     * Mark all unread messages in a conversation as read
     * 
     * @param userId The ID of the user
     * @param conversationId The ID of the conversation
     */
    void markAsRead(String userId, String conversationId);
    
    /**
     * Get total count of unread messages for a user
     * 
     * @param userId The ID of the user
     * @return Total count of unread messages
     */
    Long getUnreadCount(String userId);
}
