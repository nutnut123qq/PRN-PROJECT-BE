package com.se.hub.application.projectmanagementservice.blogmanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "blog_vote", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"blog_id", "user_id"})
})
public class BlogVote extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "blog_id", nullable = false)
    private Blog blog;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "vote_type", nullable = false)
    private VoteType voteType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlogVote blogVote)) return false;
        return getId() != null && getId().equals(blogVote.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
