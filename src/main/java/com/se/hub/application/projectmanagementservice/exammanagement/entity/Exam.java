package com.se.hub.application.projectmanagementservice.exammanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Exam extends BaseEntity {

    @Column(name = "exam_type", length = 50)
    private String examType;
    
    @Column(name = "exam_name", length = 255)
    private String examName;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_code_id")
    private SubjectCode subjectCode;
    
    @Column(name = "uploaded_by", length = 255)
    private String uploadedBy;
    
    @Column(name = "descript", columnDefinition = "TEXT")
    private String descript;
    
    @Column(name = "semester", length = 50)
    private String semester;
    
    @Column(name = "major", length = 100)
    private String major;
    
    @Column(name = "is_approved", nullable = false)
    private Boolean isApproved = false;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Exam exam)) return false;
        return getId() != null && getId().equals(exam.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}