package com.se.hub.application.projectmanagementservice.chatmanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "message")
public class Message extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "is_read")
    private Boolean isRead = false;
    
    @Column(name = "sent_at")
    private Long sentAt;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Message message)) return false;
        return getId() != null && getId().equals(message.getId());
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
