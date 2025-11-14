package com.se.hub.application.projectmanagementservice.blogmanagement.service.impl;

import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.JwtUtil;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageConstants;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.CreateBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.UpdateBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.BlogResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.blogmanagement.mapper.BlogMapper;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogRepository;
import com.se.hub.application.projectmanagementservice.blogmanagement.policy.BlogApprovalPolicy;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogService;
import com.se.hub.application.projectmanagementservice.blogmanagement.exception.BlogErrorCode;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Category;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.CategoryRepository;
import com.se.hub.application.projectmanagementservice.interactionmanagement.service.CommentService;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.StartDefinedRole;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserUtilService;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Service
@Slf4j
public class BlogServiceImpl implements BlogService {
    
    private final BlogRepository blogRepository;
    private final BlogMapper blogMapper;
    private final UserUtilService userUtilService;
    private final CommentService commentService;
    private final CategoryRepository categoryRepository;
    private final com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogVoteRepository blogVoteRepository;
    private final com.se.hub.application.projectmanagementservice.interactionmanagement.repository.CommentRepository commentRepository;
    private final BlogApprovalPolicy blogApprovalPolicy;
    
    public BlogServiceImpl(
            BlogRepository blogRepository,
            BlogMapper blogMapper,
            UserUtilService userUtilService,
            @Lazy CommentService commentService,
            CategoryRepository categoryRepository,
            com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogVoteRepository blogVoteRepository,
            com.se.hub.application.projectmanagementservice.interactionmanagement.repository.CommentRepository commentRepository,
            BlogApprovalPolicy blogApprovalPolicy
    ) {
        this.blogRepository = blogRepository;
        this.blogMapper = blogMapper;
        this.userUtilService = userUtilService;
        this.commentService = commentService;
        this.categoryRepository = categoryRepository;
        this.blogVoteRepository = blogVoteRepository;
        this.commentRepository = commentRepository;
        this.blogApprovalPolicy = blogApprovalPolicy;
    }
    
    /**
     * Create a new blog.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * The synchronous approach is preferred over async patterns with virtual threads.
     */
    @Override
    @Transactional
    public BlogResponse createBlog(CreateBlogRequest request) {
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        
        // Blocking I/O - virtual thread yields here
        Category category = null;
        if (StringUtils.hasText(request.getCategoryId())) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> BlogErrorCode.CATEGORY_NOT_FOUND.toException(request.getCategoryId()));
        }
        
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setImageUrl(request.getImageUrl());
        blog.setIsApproved(blogApprovalPolicy.resolveApprovalForCreate(currentUser, request.getIsApproved()));
        blog.setUser(currentUser);
        blog.setCategory(category);
        blog.setSemester(request.getSemester());
        blog.setCmtCount(BlogMessageConstants.INITIAL_COMMENT_COUNT);
        blog.setReactCount(BlogMessageConstants.INITIAL_REACT_COUNT);
        blog.setViewCount(BlogMessageConstants.INITIAL_VIEW_COUNT);
        
        // Blocking I/O - virtual thread yields here
        Blog savedBlog = blogRepository.save(blog);
        return blogMapper.toBlogResponse(savedBlog);
    }
    
    /**
     * Update an existing blog.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     */
    @Override
    @Transactional
    public BlogResponse updateBlog(String blogId, UpdateBlogRequest request) {
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        
        // Blocking I/O - virtual thread yields here
        Optional<Blog> blogOpt = blogRepository.findByIdAndUserId(blogId, currentUser.getId());
        if (blogOpt.isEmpty()) {
            throw BlogErrorCode.BLOG_NOT_FOUND.toException(blogId);
        }
        
        Blog blog = blogOpt.get();
        
        if (StringUtils.hasText(request.getTitle())) {
            blog.setTitle(request.getTitle());
        }
        if (StringUtils.hasText(request.getContent())) {
            blog.setContent(request.getContent());
        }
        if (StringUtils.hasText(request.getImageUrl())) {
            blog.setImageUrl(request.getImageUrl());
        }
        boolean resolvedApproval = blogApprovalPolicy.resolveApprovalForUpdate(currentUser, blog, request.getIsApproved());
        if (StringUtils.hasText(request.getCategoryId())) {
            // Blocking I/O - virtual thread yields here
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> BlogErrorCode.CATEGORY_NOT_FOUND.toException(request.getCategoryId()));
            blog.setCategory(category);
        }
        if (request.getSemester() != null) {
            blog.setSemester(request.getSemester());
        }
        
        // Blocking I/O - virtual thread yields here
        blog.setIsApproved(resolvedApproval);
        Blog updatedBlog = blogRepository.save(blog);
        return blogMapper.toBlogResponse(updatedBlog);
    }
    
    /**
     * Get blog by ID.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     * View count increment is also synchronous - virtual thread yields during the atomic update.
     */
    @Override
    @Transactional
    public BlogResponse getBlogById(String blogId) {
        // Blocking I/O - virtual thread yields here
        Optional<Blog> blogOpt = blogRepository.findById(blogId);
        if (blogOpt.isEmpty()) {
            throw BlogErrorCode.BLOG_NOT_FOUND.toException(blogId);
        }
        
        Blog blog = blogOpt.get();
        
        String currentUserId = userUtilService.getIdCurrentUser();
        boolean isOwner = currentUserId != null && currentUserId.equals(blog.getUser().getId());
        boolean isModerator = JwtUtil.hasRole(StartDefinedRole.ADMIN) || JwtUtil.hasRole(StartDefinedRole.STAFF);
        boolean isApproved = Boolean.TRUE.equals(blog.getIsApproved());
        if (!isApproved && !isOwner && !isModerator) {
            throw BlogErrorCode.BLOG_NOT_APPROVED_ACCESS.toException();
        }
        
        if (isApproved) {
            // Increment view count (atomic update - virtual thread yields here)
            incrementViewCount(blogId);
        }
        
        return blogMapper.toBlogResponse(blog);
    }
    
    /**
     * Delete a blog.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     */
    @Override
    @Transactional
    public void deleteBlog(String blogId) {
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        
        // Blocking I/O - virtual thread yields here
        Optional<Blog> blogOpt = blogRepository.findByIdAndUserId(blogId, currentUser.getId());
        if (blogOpt.isEmpty()) {
            throw BlogErrorCode.BLOG_NOT_FOUND.toException(blogId);
        }
        
        Blog blog = blogOpt.get();
        
        // Blocking I/O - virtual thread yields here
        blogVoteRepository.deleteAllByBlog(blog);
        
        // Blocking I/O - virtual thread yields here
        // Delete all comments associated with this blog
        commentService.deleteAllByTarget("BLOG", blogId);
        
        // Blocking I/O - virtual thread yields here
        blogRepository.delete(blog);
    }
    
    /**
     * Get all blogs with pagination and filters.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    public PagingResponse<BlogResponse> getAllBlogs(String searchText, Integer semester, String categoryId, PagingRequest pagingRequest) {
        Sort sort = PagingUtil.createSort(pagingRequest);
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );
        
        // Blocking I/O - virtual thread yields here during database query
        Page<Blog> blogPage = blogRepository.findByFilters(searchText, semester, categoryId, pageRequest);
        
        // Map từng blog một để đảm bảo @AfterMapping được gọi
        // MapStruct @AfterMapping có thể không hoạt động đúng với List mapping
        List<BlogResponse> blogResponses = blogPage.getContent().stream()
                .map(blog -> blogMapper.toBlogResponse(blog))
                .collect(Collectors.toList());
        
        return new PagingResponse<>(blogResponses, pagingRequest, blogPage.getTotalElements());
    }
    
    /**
     * Get blogs by user ID with pagination.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    public PagingResponse<BlogResponse> getBlogsByUserId(String userId, PagingRequest pagingRequest) {
        Sort sort = PagingUtil.createSort(pagingRequest);
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );
        
        // Blocking I/O - virtual thread yields here during database query
        String currentUserId = userUtilService.getIdCurrentUser();
        boolean isOwner = currentUserId != null && currentUserId.equals(userId);
        boolean isModerator = JwtUtil.hasRole(StartDefinedRole.ADMIN) || JwtUtil.hasRole(StartDefinedRole.STAFF);
        boolean includeDrafts = isOwner || isModerator;
        
        Page<Blog> blogPage = blogRepository.findByUserIdWithPaging(userId, includeDrafts, pageRequest);
        // Map từng blog một để đảm bảo @AfterMapping được gọi
        List<BlogResponse> blogResponses = blogPage.getContent().stream()
                .map(blog -> blogMapper.toBlogResponse(blog))
                .collect(Collectors.toList());
        
        return new PagingResponse<>(blogResponses, pagingRequest, blogPage.getTotalElements());
    }
    
    /**
     * Get most popular blogs with pagination.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    public PagingResponse<BlogResponse> getMostPopularBlogs(PagingRequest pagingRequest) {
        Sort sort = PagingUtil.createSort(pagingRequest);
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );
        
        // Blocking I/O - virtual thread yields here during database query
        Page<Blog> blogPage = blogRepository.findMostPopularBlogs(pageRequest);
        // Map từng blog một để đảm bảo @AfterMapping được gọi
        List<BlogResponse> blogResponses = blogPage.getContent().stream()
                .map(blog -> blogMapper.toBlogResponse(blog))
                .collect(Collectors.toList());
        
        return new PagingResponse<>(blogResponses, pagingRequest, blogPage.getTotalElements());
    }
    
    /**
     * Get most liked blogs with pagination.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    public PagingResponse<BlogResponse> getMostLikedBlogs(PagingRequest pagingRequest) {
        Sort sort = PagingUtil.createSort(pagingRequest);
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );
        
        // Blocking I/O - virtual thread yields here during database query
        Page<Blog> blogPage = blogRepository.findMostLikedBlogs(pageRequest);
        // Map từng blog một để đảm bảo @AfterMapping được gọi
        List<BlogResponse> blogResponses = blogPage.getContent().stream()
                .map(blog -> blogMapper.toBlogResponse(blog))
                .collect(Collectors.toList());
        
        return new PagingResponse<>(blogResponses, pagingRequest, blogPage.getTotalElements());
    }
    
    /**
     * Atomically increment view count for a blog.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O.
     * The atomic UPDATE query is executed synchronously - virtual thread yields during the operation.
     */
    @Override
    @Transactional
    public void incrementViewCount(String blogId) {
        // Blocking I/O - virtual thread yields here (atomic UPDATE query)
        blogRepository.incrementViewCount(blogId);
    }
    
    /**
     * Get latest blogs (limited to 5).
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during the database query, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    public List<BlogResponse> getLatestBlogs() {
        PageRequest pageRequest = PageRequest.of(0, 5);
        // Blocking I/O - virtual thread yields here during database query
        List<Blog> blogs = blogRepository.findTop5ByOrderByCreatedDateDesc(pageRequest);
        // Map từng blog một để đảm bảo @AfterMapping được gọi
        return blogs.stream()
                .map(blog -> blogMapper.toBlogResponse(blog))
                .collect(Collectors.toList());
    }
    
    /**
     * Update blog react count by counting votes.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * 
     * Note: This method is kept for backward compatibility but is no longer used
     * in favor of atomic increment/decrement operations.
     */
    @Override
    @Transactional
    public void updateBlogReactCount(String blogId) {
        // Blocking I/O - virtual thread yields here
        Optional<Blog> blogOpt = blogRepository.findById(blogId);
        if (blogOpt.isPresent()) {
            Blog blog = blogOpt.get();
            
            // Blocking I/O - virtual thread yields here
            // Count total votes (upvotes + downvotes)
            long upvoteCount = blogVoteRepository.countByBlogAndVoteType(blog, 
                    com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType.UP);
            // Blocking I/O - virtual thread yields here
            long downvoteCount = blogVoteRepository.countByBlogAndVoteType(blog,
                    com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType.DOWN);
            
            int totalReactCount = (int)(upvoteCount + downvoteCount);
            blog.setReactCount(totalReactCount);
            // Blocking I/O - virtual thread yields here
            blogRepository.save(blog);
        }
    }
    
    /**
     * Update blog comment count by counting comments.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * 
     * Note: This method is kept for backward compatibility but is no longer used
     * in favor of atomic increment/decrement operations.
     */
    @Override
    @Transactional
    public void updateBlogCommentCount(String blogId) {
        // Blocking I/O - virtual thread yields here
        Optional<Blog> blogOpt = blogRepository.findById(blogId);
        if (blogOpt.isPresent()) {
            Blog blog = blogOpt.get();
            
            // Blocking I/O - virtual thread yields here
            // Count comments for this blog (excluding deleted comments)
            long commentCount = commentRepository.countByTargetTypeAndTargetIdAndIsDeletedFalse("BLOG", blogId);
            
            blog.setCmtCount((int)commentCount);
            // Blocking I/O - virtual thread yields here
            blogRepository.save(blog);
        }
    }
    
    /**
     * Atomically increment or decrement comment count for a blog.
     * This prevents race conditions and avoids counting all comments.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * 
     * @param blogId The blog ID
     * @param delta The change in comment count (positive for increment, negative for decrement)
     */
    @Override
    @Transactional
    public void incrementCommentCount(String blogId, int delta) {
        // Blocking I/O - virtual thread yields here
        blogRepository.incrementCommentCount(blogId, delta);
    }
}
