package com.se.hub.application.projectmanagementservice.interactionmanagement.entity;

import com.se.hub.application.common.constant.BaseFieldConstant;
import com.se.hub.application.common.constant.FieldNames;
import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.interactionmanagement.constant.CommentConstant;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class Comment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = FieldNames.USER_ID, referencedColumnName = BaseFieldConstant.ID, nullable = false)
    User user;

    String targetType;
    String targetId;
    String content;
    boolean isDeleted;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = CommentConstant.PARENT_COMMENT_ID, referencedColumnName = BaseFieldConstant.ID)
    Comment parentComment;

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    Set<Comment> replies;
}
