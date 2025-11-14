package com.se.hub.application.projectmanagementservice.blogmanagement.repository;

import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.BlogVote;
import com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlogVoteRepository extends JpaRepository<BlogVote, String> {
    
    Optional<BlogVote> findByBlogAndUser(Blog blog, User user);
    
    /**
     * Find vote with pessimistic write lock to prevent race conditions.
     * This ensures only one transaction can modify the vote at a time.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bv FROM BlogVote bv WHERE bv.blog.id = :blogId AND bv.user.id = :userId")
    Optional<BlogVote> findByBlogAndUserWithLock(@Param("blogId") String blogId, @Param("userId") String userId);
    
    long countByBlogAndVoteType(Blog blog, VoteType voteType);
    
    void deleteByBlogAndUser(Blog blog, User user);
    
    void deleteAllByBlog(Blog blog);
}
