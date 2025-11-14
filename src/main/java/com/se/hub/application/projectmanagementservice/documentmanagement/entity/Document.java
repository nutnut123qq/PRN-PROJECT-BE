package com.se.hub.application.projectmanagementservice.documentmanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class Document extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String documentName;

    @Column(length = 1000)
    private String descript;

    @Column(length = 50)
    private String semester;

    @Column(length = 100)
    private String major;

    @Column(nullable = false)
    private String uploadedBy;

    // Relationship with SubjectCode
    @ManyToOne
    @JoinColumn(name = "subject_code_id")
    private SubjectCode subjectCode;

    // File storage fields
    @Column(length = 500)
    private String filePath;  // Path to uploaded file

    @Column(length = 20)
    private String fileType;  // pdf, docx, txt, etc.

    @Column
    private Long fileSize;  // File size in bytes
    
    @Column(name = "is_approved", nullable = false)
    private Boolean isApproved = false;
}
