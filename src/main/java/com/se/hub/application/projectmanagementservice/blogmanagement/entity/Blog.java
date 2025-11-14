package com.se.hub.application.projectmanagementservice.blogmanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "blog")
public class Blog extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
    
    @Column(name = "semester")
    private Integer semester;
    
    @Column(name = "cmt_count")
    private Integer cmtCount;
    
    @Column(name = "react_count")
    private Integer reactCount;
    
    @Column(name = "view_count")
    private Integer viewCount;
    
    @Column(name = "title", columnDefinition = "varchar(255)")
    private String title;
    
    @Column(name = "content", columnDefinition = "text")
    private String content;
    
    @Column(name = "image_url", columnDefinition = "text")
    private String imageUrl;
    
    @Column(name = "is_approved", nullable = false)
    private Boolean isApproved = false;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Blog blog)) return false;
        return getId() != null && getId().equals(blog.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
