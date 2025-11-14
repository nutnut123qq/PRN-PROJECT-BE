package com.se.hub.application.projectmanagementservice.administration.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.administration.constant.AdminConstant;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateBlogRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminBlogResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.BlogStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.mapper.AdminBlogMapper;
import com.se.hub.application.projectmanagementservice.administration.service.AdminBlogService;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogRepository;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogVoteRepository;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Category;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.CategoryRepository;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.CommentService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Service
@Slf4j
public class AdminBlogServiceImpl implements AdminBlogService {

    private final BlogRepository blogRepository;
    private final AdminBlogMapper adminBlogMapper;
    private final CommentService commentService;
    private final CategoryRepository categoryRepository;
    private final BlogVoteRepository blogVoteRepository;
    private final com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogService blogService;
    private final UserStatsService userStatsService;
    
    public AdminBlogServiceImpl(
            BlogRepository blogRepository,
            AdminBlogMapper adminBlogMapper,
            CommentService commentService,
            CategoryRepository categoryRepository,
            BlogVoteRepository blogVoteRepository,
            @Lazy com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogService blogService,
            UserStatsService userStatsService) {
        this.blogRepository = blogRepository;
        this.adminBlogMapper = adminBlogMapper;
        this.commentService = commentService;
        this.categoryRepository = categoryRepository;
        this.blogVoteRepository = blogVoteRepository;
        this.blogService = blogService;
        this.userStatsService = userStatsService;
    }

    @Override
    @Transactional
    public AdminBlogResponse updateBlog(String id, UpdateBlogRequest request) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.BLOG_NOT_FOUND
                ));

        if (StringUtils.hasText(request.getTitle())) {
            blog.setTitle(request.getTitle());
        }

        if (StringUtils.hasText(request.getContent())) {
            blog.setContent(request.getContent());
        }
        
        if (StringUtils.hasText(request.getImageUrl())) {
            blog.setImageUrl(request.getImageUrl());
        }
        
        if (request.getIsApproved() != null) {
            blog.setIsApproved(request.getIsApproved());
        }
        
        if (StringUtils.hasText(request.getCategoryId())) {
            Category category = categoryRepository.findById(request.getCategoryId()).orElse(null);
            blog.setCategory(category);
        }
        
        if (request.getSemester() != null) {
            blog.setSemester(request.getSemester());
        }

        Blog updatedBlog = blogRepository.save(blog);
        return adminBlogMapper.toResponse(updatedBlog);
    }

    @Override
    public AdminBlogResponse getBlogById(String id) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.BLOG_NOT_FOUND
                ));

        return adminBlogMapper.toResponse(blog);
    }

    @Override
    @Transactional
    public void deleteBlog(String id) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.BLOG_NOT_FOUND
                ));

        log.info("[AdminBlogService] Deleting blog: {} and all related data", id);

        try {
            // 1. Delete all comments associated with this blog
            log.debug("[AdminBlogService] Deleting comments for blog: {}", id);
            commentService.deleteAllByTarget("BLOG", id);
            
            // 2. Delete all votes (likes/dislikes) associated with this blog
            log.debug("[AdminBlogService] Deleting votes for blog: {}", id);
            blogVoteRepository.deleteAllByBlog(blog);
            
            // 3. Delete the blog itself
            // Note: Views count, react count, comment count are stored in the blog entity, deleting the blog removes them
            // Note: Image URL is just a string reference to Cloudinary, the image remains in cloud storage
            log.debug("[AdminBlogService] Deleting blog entity: {}", id);
            blogRepository.delete(blog);
            
            log.info("[AdminBlogService] Successfully deleted blog: {} and all related data", id);
        } catch (Exception e) {
            log.error("[AdminBlogService] Error deleting blog: {}", id, e);
            throw new AppException(
                    MessageCodeConstant.M009_INTERNAL_SERVER_ERROR,
                    "Failed to delete blog and related data: " + e.getMessage()
            );
        }
    }

    @Override
    public PagingResponse<AdminBlogResponse> getAllBlogs(
            String searchText,
            String author,
            PagingRequest pagingRequest
    ) {
        Specification<Blog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search by title or content
            if (StringUtils.hasText(searchText)) {
                Predicate titlePredicate = cb.like(cb.lower(root.get("title")), "%" + searchText.toLowerCase() + "%");
                Predicate contentPredicate = cb.like(cb.lower(root.get("content")), "%" + searchText.toLowerCase() + "%");
                predicates.add(cb.or(titlePredicate, contentPredicate));
            }

            // Filter by author
            if (StringUtils.hasText(author)) {
                predicates.add(cb.equal(cb.lower(root.get("user").get("username")), author.toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = pagingRequest.getSortRequest() != null 
            ? PagingUtil.createSort(pagingRequest)
            : Sort.by(Sort.Direction.DESC, "createdDate");
            
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );

        Page<Blog> page = blogRepository.findAll(spec, pageRequest);
        List<AdminBlogResponse> items = adminBlogMapper.toListResponse(page.getContent());

        return new PagingResponse<>(
                items,
                pagingRequest,
                page.getTotalElements()
        );
    }

    @Override
    public BlogStatsResponse getBlogStats() {
        long totalBlogs = blogRepository.count();

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Specification<Blog> todaySpec = (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdDate"), todayStart);
        long blogsToday = blogRepository.count(todaySpec);

        LocalDateTime weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)).atStartOfDay();
        Specification<Blog> weekSpec = (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdDate"), weekStart);
        long blogsThisWeek = blogRepository.count(weekSpec);

        LocalDateTime monthStart = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
        Specification<Blog> monthSpec = (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdDate"), monthStart);
        long blogsThisMonth = blogRepository.count(monthSpec);

        return BlogStatsResponse.builder()
                .totalBlogs(totalBlogs)
                .blogsToday(blogsToday)
                .blogsThisWeek(blogsThisWeek)
                .blogsThisMonth(blogsThisMonth)
                .build();
    }
    
    @Override
    @Transactional
    public void syncAllBlogCounts() {
        // Get all blogs
        List<Blog> allBlogs = blogRepository.findAll();
        
        // Update counts for each blog
        for (Blog blog : allBlogs) {
            blogService.updateBlogReactCount(blog.getId());
            blogService.updateBlogCommentCount(blog.getId());
        }
    }
    
    @Override
    @Transactional
    public AdminBlogResponse approveBlog(String id) {
        log.info("[DEBUG-APPROVE] approveBlog called for blogId: {}", id);
        
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[DEBUG-APPROVE] Blog not found with id: {}", id);
                    return new AppException(
                            MessageCodeConstant.M003_NOT_FOUND,
                            AdminConstant.BLOG_NOT_FOUND
                    );
                });
        
        boolean wasApproved = blog.getIsApproved();
        String blogOwnerId = blog.getUser().getId();
        String blogOwnerName = blog.getUser().getProfile() != null && blog.getUser().getProfile().getFullName() != null
                ? blog.getUser().getProfile().getFullName()
                : blogOwnerId;
        
        log.info("[DEBUG-APPROVE] Blog found - id: {}, owner: {} ({}), current approval: {}", 
                id, blogOwnerName, blogOwnerId, wasApproved);
        
        // Toggle approval status
        blog.setIsApproved(!blog.getIsApproved());
        
        log.info("[DEBUG-APPROVE] Toggled approval status from {} to {}", wasApproved, blog.getIsApproved());
        
        // If blog is being approved (from false to true), increment postsUploaded
        if (!wasApproved && blog.getIsApproved()) {
            log.info("[DEBUG-APPROVE] Blog is being APPROVED. Calling incrementPostsUploaded for userId: {}", blogOwnerId);
            try {
                userStatsService.incrementPostsUploaded(blogOwnerId);
                log.info("[DEBUG-APPROVE] ✓ Successfully incremented postsUploaded for user: {} after approving blog: {}", blogOwnerId, id);
            } catch (Exception e) {
                log.error("[DEBUG-APPROVE] ✗ FAILED to increment postsUploaded for user: {}", blogOwnerId, e);
            }
        }
        // If blog is being unapproved (from true to false), decrement postsUploaded
        else if (wasApproved && !blog.getIsApproved()) {
            log.info("[DEBUG-APPROVE] Blog is being UNAPPROVED. Calling decrementPostsUploaded for userId: {}", blogOwnerId);
            try {
                userStatsService.decrementPostsUploaded(blogOwnerId);
                log.info("[DEBUG-APPROVE] ✓ Successfully decremented postsUploaded for user: {} after unapproving blog: {}", blogOwnerId, id);
            } catch (Exception e) {
                log.error("[DEBUG-APPROVE] ✗ FAILED to decrement postsUploaded for user: {}", blogOwnerId, e);
            }
        } else {
            log.warn("[DEBUG-APPROVE] No stats update needed. wasApproved={}, isApproved={}", wasApproved, blog.getIsApproved());
        }
        
        Blog updatedBlog = blogRepository.save(blog);
        log.info("[DEBUG-APPROVE] Blog saved with new approval status: {}", updatedBlog.getIsApproved());
        
        return adminBlogMapper.toResponse(updatedBlog);
    }
}
