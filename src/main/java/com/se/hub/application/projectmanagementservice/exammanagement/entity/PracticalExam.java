package com.se.hub.application.projectmanagementservice.exammanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import jakarta.persistence.Column;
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
public class PracticalExam extends BaseEntity {

    @Column(name = "exam_id", length = 255)
    private String examId;
    
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PracticalExam practicalExam)) return false;
        return getId() != null && getId().equals(practicalExam.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
