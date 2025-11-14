package com.se.hub.application.projectmanagementservice.chatmanagement.repository;

import com.se.hub.application.projectmanagementservice.chatmanagement.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, String> {
    
    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.user1.id = :userId1 AND c.user2.id = :userId2) OR " +
           "(c.user1.id = :userId2 AND c.user2.id = :userId1)")
    Optional<Conversation> findByUsers(@Param("userId1") String userId1, 
                                       @Param("userId2") String userId2);
    
    @Query("SELECT c FROM Conversation c WHERE c.user1.id = :userId OR c.user2.id = :userId " +
           "ORDER BY c.lastMessageTime DESC")
    List<Conversation> findByUserId(@Param("userId") String userId);
    
    @Query("SELECT DISTINCT c FROM Conversation c " +
           "LEFT JOIN FETCH c.user1 u1 " +
           "LEFT JOIN FETCH c.user2 u2 " +
           "LEFT JOIN FETCH u1.profile p1 " +
           "LEFT JOIN FETCH u2.profile p2 " +
           "WHERE c.user1.id = :userId OR c.user2.id = :userId " +
           "ORDER BY c.lastMessageTime DESC")
    List<Conversation> findByUserIdWithUsers(@Param("userId") String userId);
    
    @Query("SELECT DISTINCT c FROM Conversation c " +
           "LEFT JOIN FETCH c.user1 u1 " +
           "LEFT JOIN FETCH c.user2 u2 " +
           "LEFT JOIN FETCH u1.profile p1 " +
           "LEFT JOIN FETCH u2.profile p2 " +
           "WHERE c.user1.id = :userId OR c.user2.id = :userId " +
           "ORDER BY c.lastMessageTime DESC")
    Page<Conversation> findByUserIdWithUsers(@Param("userId") String userId, Pageable pageable);
}
