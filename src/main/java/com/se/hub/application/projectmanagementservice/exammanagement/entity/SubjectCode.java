package com.se.hub.application.projectmanagementservice.exammanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "subject_code", 
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"code"})
    }
)
public class SubjectCode extends BaseEntity {

    @Column(name = "code", length = 100, nullable = false, unique = true)
    private String code;
    
    @Column(name = "semester", length = 50, nullable = false)
    private String semester;
    
    @Column(name = "major", length = 100, nullable = false)
    private String major;

    @OneToMany(mappedBy = "subjectCode")
    private List<Exam> exams = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SubjectCode subjectCode)) return false;
        return getId() != null && getId().equals(subjectCode.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}


