package com.se.hub.application.projectmanagementservice.chatmanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.chatmanagement.constant.ChatConstant;
import com.se.hub.application.projectmanagementservice.chatmanagement.constant.ChatMessageConstant;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.request.SendMessageRequest;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.ConversationResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.dto.response.MessageResponse;
import com.se.hub.application.projectmanagementservice.chatmanagement.entity.Conversation;
import com.se.hub.application.projectmanagementservice.chatmanagement.entity.Message;
import com.se.hub.application.projectmanagementservice.chatmanagement.repository.ConversationRepository;
import com.se.hub.application.projectmanagementservice.chatmanagement.repository.MessageRepository;
import com.se.hub.application.projectmanagementservice.chatmanagement.service.ChatRealtimeService;
import com.se.hub.application.projectmanagementservice.chatmanagement.service.ChatService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {
    
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChatRealtimeService chatRealtimeService;
    
    @Override
    @Transactional
    public MessageResponse sendMessage(String senderId, SendMessageRequest request) {
        log.info("Sending message from user {} to user {}", senderId, request.getReceiverId());
        
        // Validate business rules
        if (senderId.equals(request.getReceiverId())) {
            throw new AppException(
                MessageCodeConstant.M005_INVALID,
                ChatMessageConstant.CANNOT_SEND_TO_SELF
            );
        }
        
        if (request.getContent().length() > ChatConstant.MAX_MESSAGE_LENGTH) {
            throw new AppException(
                MessageCodeConstant.M005_INVALID,
                ChatMessageConstant.MESSAGE_CONTENT_TOO_LONG
            );
        }
        
        User sender = userRepository.findById(senderId)
            .orElseThrow(() -> new AppException(
                MessageCodeConstant.M003_NOT_FOUND,
                ChatMessageConstant.SENDER_NOT_FOUND
            ));
        User receiver = userRepository.findById(request.getReceiverId())
            .orElseThrow(() -> new AppException(
                MessageCodeConstant.M003_NOT_FOUND,
                ChatMessageConstant.RECEIVER_NOT_FOUND
            ));
        
        // Find or create conversation
        Conversation conversation = conversationRepository
            .findByUsers(senderId, request.getReceiverId())
            .orElseGet(() -> {
                Conversation newConv = new Conversation();
                newConv.setUser1(sender);
                newConv.setUser2(receiver);
                return conversationRepository.save(newConv);
            });
        
        // Create message
        Long currentTime = System.currentTimeMillis();
        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(request.getContent());
        message.setIsRead(false);
        message.setSentAt(currentTime);
        
        message = messageRepository.save(message);
        
        // Update conversation last message time
        conversation.setLastMessageTime(currentTime);
        conversationRepository.save(conversation);
        
        // Build response
        MessageResponse response = buildMessageResponse(message);
        
        // Broadcast message via WebSocket to both sender and receiver
        chatRealtimeService.broadcastMessage(response, senderId, request.getReceiverId(), conversation.getId());
        
        // Build conversation responses for both users
        ConversationResponse senderConversationResponse = buildConversationResponse(conversation, senderId);
        ConversationResponse receiverConversationResponse = buildConversationResponse(conversation, request.getReceiverId());
        
        // Broadcast conversation updates to both users
        chatRealtimeService.broadcastConversationUpdate(
            senderConversationResponse, 
            conversation.getId(), 
            senderId, 
            request.getReceiverId()
        );
        chatRealtimeService.broadcastConversationUpdate(
            receiverConversationResponse, 
            conversation.getId(), 
            senderId, 
            request.getReceiverId()
        );
        
        // Update unread counts for both users
        Long senderUnreadCount = messageRepository.countUnreadMessages(senderId);
        Long receiverUnreadCount = messageRepository.countUnreadMessages(request.getReceiverId());
        
        chatRealtimeService.sendUnreadCountUpdate(senderId, senderUnreadCount);
        chatRealtimeService.sendUnreadCountUpdate(request.getReceiverId(), receiverUnreadCount);
        
        log.debug("Message sent successfully: messageId={}", message.getId());
        return response;
    }
    
    @Override
    public PagingResponse<ConversationResponse> getConversations(String userId, PagingRequest pagingRequest) {
        log.info("Retrieving conversations for user {} with pagination: page={}, size={}", userId, pagingRequest.getPage(), pagingRequest.getSize());
        
        Sort sort = pagingRequest.getSortRequest() != null
                ? PagingUtil.createSort(pagingRequest)
                : Sort.by(Sort.Direction.DESC, "lastMessageTime");
        
        int validatedSize = Math.min(pagingRequest.getSize(), ChatConstant.MAX_PAGE_SIZE);
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                validatedSize,
                sort
        );
        
        // Use optimized query with JOIN FETCH to avoid N+1
        Page<Conversation> conversationPage = conversationRepository.findByUserIdWithUsers(userId, pageRequest);
        List<Conversation> conversations = conversationPage.getContent();
        
        // Batch load last messages and unread counts to avoid N+1
        List<ConversationResponse> responses = new ArrayList<>();
        for (Conversation conv : conversations) {
            User otherUser = conv.getUser1().getId().equals(userId) 
                ? conv.getUser2() : conv.getUser1();
            
            // Get last message using optimized query
            List<Message> lastMessages = messageRepository
                .findLastMessageByConversation(conv.getId(), PageRequest.of(0, 1));
            
            String lastMessage = lastMessages.isEmpty() ? "" : lastMessages.get(0).getContent();
            
            // Count unread messages using optimized COUNT query
            Long unreadCount = messageRepository.countUnreadByConversation(conv.getId(), userId);
            
            ConversationResponse response = ConversationResponse.builder()
                .id(conv.getId())
                .otherUserId(otherUser.getId())
                .otherUserName(otherUser.getProfile() != null ? otherUser.getProfile().getFullName() : otherUser.getId())
                .otherUserAvatar(otherUser.getProfile() != null ? otherUser.getProfile().getAvtUrl() : null)
                .lastMessage(lastMessage)
                .lastMessageTime(conv.getLastMessageTime())
                .unreadCount(unreadCount)
                .build();
            
            responses.add(response);
        }
        
        log.debug("Retrieved {} conversations for user {}", responses.size(), userId);
        return new PagingResponse<>(
                responses,
                pagingRequest,
                conversationPage.getTotalElements()
        );
    }
    
    @Override
    public PagingResponse<MessageResponse> getMessages(String userId, String otherUserId, PagingRequest pagingRequest) {
        log.info("Retrieving messages between user {} and user {} with pagination: page={}, size={}", userId, otherUserId, pagingRequest.getPage(), pagingRequest.getSize());
        
        // If conversation doesn't exist yet (first message), return empty list
        Conversation conversation = conversationRepository
            .findByUsers(userId, otherUserId)
            .orElse(null);
        
        if (conversation == null) {
            log.debug("Conversation doesn't exist yet for users {} and {}, returning empty messages", userId, otherUserId);
            return new PagingResponse<>(new ArrayList<>(), pagingRequest, 0L);
        }
        
        // Validate user has access to this conversation
        validateConversationAccess(userId, conversation);
        
        Sort sort = pagingRequest.getSortRequest() != null
                ? PagingUtil.createSort(pagingRequest)
                : Sort.by(Sort.Direction.DESC, "sentAt");
        
        int validatedSize = Math.min(pagingRequest.getSize(), ChatConstant.MAX_PAGE_SIZE);
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                validatedSize,
                sort
        );
        
        Page<Message> messagePage = messageRepository.findByConversationIdOrderBySentAtDesc(conversation.getId(), pageRequest);
        
        List<MessageResponse> items = messagePage.getContent().stream()
            .map(this::buildMessageResponse)
            .collect(Collectors.toList());
        
        log.debug("Retrieved {} messages for conversation {}", items.size(), conversation.getId());
        return new PagingResponse<>(
                items,
                pagingRequest,
                messagePage.getTotalElements()
        );
    }
    
    @Override
    @Transactional
    public void markAsRead(String userId, String conversationId) {
        log.info("Marking messages as read for user {} in conversation {}", userId, conversationId);
        
        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new AppException(
                MessageCodeConstant.M003_NOT_FOUND,
                ChatMessageConstant.CONVERSATION_NOT_FOUND
            ));
        
        // Validate user has access to this conversation
        validateConversationAccess(userId, conversation);
        
        messageRepository.markAsReadByConversation(conversationId, userId);
        
        // Update unread count for the user
        Long unreadCount = messageRepository.countUnreadMessages(userId);
        chatRealtimeService.sendUnreadCountUpdate(userId, unreadCount);
        
        // Build and broadcast conversation update
        ConversationResponse conversationResponse = buildConversationResponse(conversation, userId);
        String otherUserId = conversation.getUser1().getId().equals(userId) 
            ? conversation.getUser2().getId() 
            : conversation.getUser1().getId();
        chatRealtimeService.broadcastConversationUpdate(
            conversationResponse, 
            conversationId, 
            userId, 
            otherUserId
        );
        
        log.debug("Messages marked as read successfully for user {} in conversation {}", userId, conversationId);
    }
    
    private void validateConversationAccess(String userId, Conversation conversation) {
        if (!conversation.getUser1().getId().equals(userId) && 
            !conversation.getUser2().getId().equals(userId)) {
            log.warn("Access denied: user {} attempted to access conversation {}", userId, conversation.getId());
            throw new AppException(
                MessageCodeConstant.M007_FORBIDDEN,
                ChatMessageConstant.ACCESS_DENIED
            );
        }
    }
    
    @Override
    public Long getUnreadCount(String userId) {
        log.debug("Retrieving unread count for user {}", userId);
        return messageRepository.countUnreadMessages(userId);
    }
    
    private MessageResponse buildMessageResponse(Message message) {
        User sender = message.getSender();
        return MessageResponse.builder()
            .id(message.getId())
            .conversationId(message.getConversation().getId())
            .senderId(sender.getId())
            .senderName(sender.getProfile() != null ? sender.getProfile().getFullName() : sender.getId())
            .senderAvatar(sender.getProfile() != null ? sender.getProfile().getAvtUrl() : null)
            .content(message.getContent())
            .isRead(message.getIsRead())
            .sentAt(message.getSentAt())
            .build();
    }
    
    /**
     * Build ConversationResponse for a specific user
     */
    private ConversationResponse buildConversationResponse(Conversation conversation, String userId) {
        User otherUser = conversation.getUser1().getId().equals(userId) 
            ? conversation.getUser2() 
            : conversation.getUser1();
        
        // Get last message
        List<Message> lastMessages = messageRepository
            .findLastMessageByConversation(conversation.getId(), PageRequest.of(0, 1));
        
        String lastMessage = lastMessages.isEmpty() ? "" : lastMessages.get(0).getContent();
        
        // Count unread messages
        Long unreadCount = messageRepository.countUnreadByConversation(conversation.getId(), userId);
        
        return ConversationResponse.builder()
            .id(conversation.getId())
            .otherUserId(otherUser.getId())
            .otherUserName(otherUser.getProfile() != null ? otherUser.getProfile().getFullName() : otherUser.getId())
            .otherUserAvatar(otherUser.getProfile() != null ? otherUser.getProfile().getAvtUrl() : null)
            .lastMessage(lastMessage)
            .lastMessageTime(conversation.getLastMessageTime())
            .unreadCount(unreadCount)
            .build();
    }
}

