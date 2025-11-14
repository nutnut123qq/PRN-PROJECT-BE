package com.se.hub.application.projectmanagementservice.documentmanagement.entity;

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
public class Course extends BaseEntity {
    private String courseName;
    private String specialization;
    private Integer semester;
    private Integer year;
    private String description;
}
