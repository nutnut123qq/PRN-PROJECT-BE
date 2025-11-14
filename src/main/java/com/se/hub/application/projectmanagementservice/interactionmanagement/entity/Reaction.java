package com.se.hub.application.projectmanagementservice.interactionmanagement.entity;

import com.se.hub.application.common.constant.BaseFieldConstant;
import com.se.hub.application.common.constant.FieldNames;
import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.interactionmanagement.enumration.ReactionType;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class Reaction extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = FieldNames.USER_ID, referencedColumnName = BaseFieldConstant.ID, nullable = false)
    User user;

    String targetType;
    String targetId;
    ReactionType reactionType;
}
