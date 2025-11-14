package com.se.hub.application.projectmanagementservice.blogmanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "category")
public class Category extends BaseEntity {
    
    @Column(name = "name", nullable = false, unique = true, columnDefinition = "varchar(100)")
    private String name;
    
    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category category)) return false;
        return getId() != null && getId().equals(category.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

