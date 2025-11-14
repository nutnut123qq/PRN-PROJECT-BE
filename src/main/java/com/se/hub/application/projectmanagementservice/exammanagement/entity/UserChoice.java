package com.se.hub.application.projectmanagementservice.exammanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class UserChoice extends BaseEntity {

    private String quesId;
    private String userId;
    private String examId;
    private String explanation;
    private Float points;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserChoice userChoice)) return false;
        return getId() != null && getId().equals(userChoice.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}