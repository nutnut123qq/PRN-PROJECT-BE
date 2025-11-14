package com.se.hub.application.projectmanagementservice.blogmanagement.repository;

import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogRepository extends JpaRepository<Blog, String>, JpaSpecificationExecutor<Blog> {
    
    @Query("SELECT b FROM Blog b " +
           "WHERE (:searchText IS NULL OR b.title LIKE %:searchText% OR b.content LIKE %:searchText%) " +
           "ORDER BY b.createdDate DESC")
    Page<Blog> findBySearchText(@Param("searchText") String searchText, PageRequest pageRequest);
    
    @Query("SELECT DISTINCT b FROM Blog b " +
           "LEFT JOIN FETCH b.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE b.isApproved = true " +
           "AND (:searchText IS NULL OR b.title LIKE %:searchText% OR b.content LIKE %:searchText%) " +
           "AND (:semester IS NULL OR b.semester = :semester) " +
           "AND (:categoryId IS NULL OR b.category.id = :categoryId)")
    Page<Blog> findByFilters(
            @Param("searchText") String searchText,
            @Param("semester") Integer semester,
            @Param("categoryId") String categoryId,
            PageRequest pageRequest);
    
    @Query("SELECT b FROM Blog b WHERE b.user.id = :userId ORDER BY b.createdDate DESC")
    List<Blog> findByUserId(@Param("userId") String userId);
    
    @Query("SELECT DISTINCT b FROM Blog b " +
           "LEFT JOIN FETCH b.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE b.user.id = :userId " +
           "AND (:includeDrafts = true OR b.isApproved = true) " +
           "ORDER BY b.createdDate DESC")
    Page<Blog> findByUserIdWithPaging(@Param("userId") String userId,
                                      @Param("includeDrafts") boolean includeDrafts,
                                      PageRequest pageRequest);
    
    @Query("SELECT b FROM Blog b WHERE b.id = :blogId AND b.user.id = :userId")
    Optional<Blog> findByIdAndUserId(@Param("blogId") String blogId, @Param("userId") String userId);
    
    @Query("SELECT DISTINCT b FROM Blog b " +
           "LEFT JOIN FETCH b.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE b.isApproved = true ORDER BY b.viewCount DESC, b.createdDate DESC")
    Page<Blog> findMostPopularBlogs(PageRequest pageRequest);
    
    @Query("SELECT DISTINCT b FROM Blog b " +
           "LEFT JOIN FETCH b.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE b.isApproved = true ORDER BY b.reactCount DESC, b.createdDate DESC")
    Page<Blog> findMostLikedBlogs(PageRequest pageRequest);
    
    @Query("SELECT b FROM Blog b WHERE b.isApproved = true ORDER BY b.createdDate DESC")
    List<Blog> findTop5ByOrderByCreatedDateDesc(PageRequest pageRequest);
    
    @Query("SELECT DISTINCT b FROM Blog b " +
           "LEFT JOIN FETCH b.user u " +
           "LEFT JOIN FETCH u.profile " +
           "WHERE b.isApproved = true " +
           "AND (LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(b.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Blog> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * Atomically increment view count for a blog.
     * This prevents race conditions when multiple users view the blog simultaneously.
     */
    @Modifying
    @Query("UPDATE Blog b SET b.viewCount = b.viewCount + 1 WHERE b.id = :blogId")
    void incrementViewCount(@Param("blogId") String blogId);
    
    /**
     * Atomically increment or decrement react count for a blog.
     * This prevents race conditions and avoids counting all votes.
     * @param blogId The blog ID
     * @param delta The change in react count (positive for increment, negative for decrement)
     */
    @Modifying
    @Query("UPDATE Blog b SET b.reactCount = b.reactCount + :delta WHERE b.id = :blogId")
    void incrementReactCount(@Param("blogId") String blogId, @Param("delta") int delta);
    
    /**
     * Atomically increment or decrement comment count for a blog.
     * This prevents race conditions and avoids counting all comments.
     * @param blogId The blog ID
     * @param delta The change in comment count (positive for increment, negative for decrement)
     */
    @Modifying
    @Query("UPDATE Blog b SET b.cmtCount = b.cmtCount + :delta WHERE b.id = :blogId")
    void incrementCommentCount(@Param("blogId") String blogId, @Param("delta") int delta);
    
    /**
     * Find all approved blogs by user ID and year
     * Used for contribution activity graph
     * @param userId User ID
     * @param year Year to filter blogs
     * @return List of approved blogs created in the specified year
     */
    @Query("SELECT b FROM Blog b WHERE b.user.id = :userId AND b.isApproved = true " +
           "AND YEAR(b.createdDate) = :year ORDER BY b.createdDate")
    List<Blog> findByUserIdAndIsApprovedTrueAndYear(@Param("userId") String userId, @Param("year") int year);
    
    /**
     * Find all approved blogs by user ID from November of previous year to end of current year
     * Used for contribution activity graph (53-week view)
     * @param userId User ID
     * @param startDate Start date (November 1st of previous year)
     * @param endDate End date (December 31st of current year)
     * @return List of approved blogs created in the date range
     */
    @Query("SELECT b FROM Blog b WHERE b.user.id = :userId AND b.isApproved = true " +
           "AND b.createdDate >= :startDate AND b.createdDate <= :endDate ORDER BY b.createdDate")
    List<Blog> findByUserIdAndIsApprovedTrueAndDateRange(
        @Param("userId") String userId,
        @Param("startDate") java.time.LocalDateTime startDate,
        @Param("endDate") java.time.LocalDateTime endDate);
}
