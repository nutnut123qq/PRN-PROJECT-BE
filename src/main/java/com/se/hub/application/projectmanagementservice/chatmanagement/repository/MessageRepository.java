package com.se.hub.application.projectmanagementservice.chatmanagement.repository;

import com.se.hub.application.projectmanagementservice.chatmanagement.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, String> {
    
    List<Message> findByConversationIdOrderBySentAtAsc(String conversationId);
    
    @Query("SELECT m FROM Message m WHERE m.conversation.id = :conversationId " +
           "ORDER BY m.sentAt DESC")
    List<Message> findLastMessageByConversation(@Param("conversationId") String conversationId, 
                                                 Pageable pageable);
    
    @Query("SELECT m FROM Message m WHERE m.conversation.id = :conversationId " +
           "ORDER BY m.sentAt DESC")
    Page<Message> findByConversationIdOrderBySentAtDesc(@Param("conversationId") String conversationId, 
                                                         Pageable pageable);
    
    @Query("SELECT COUNT(m) FROM Message m " +
           "WHERE m.conversation.id = :conversationId " +
           "AND m.sender.id != :userId AND m.isRead = false")
    Long countUnreadByConversation(@Param("conversationId") String conversationId, 
                                    @Param("userId") String userId);
    
    @Modifying
    @Query("UPDATE Message m SET m.isRead = true WHERE m.conversation.id = :conversationId " +
           "AND m.sender.id != :userId AND m.isRead = false")
    void markAsReadByConversation(@Param("conversationId") String conversationId, 
                                   @Param("userId") String userId);
    
    @Query("SELECT COUNT(m) FROM Message m WHERE m.conversation.id IN " +
           "(SELECT c.id FROM Conversation c WHERE c.user1.id = :userId OR c.user2.id = :userId) " +
           "AND m.sender.id != :userId AND m.isRead = false")
    Long countUnreadMessages(@Param("userId") String userId);
}
