package com.se.hub.application.projectmanagementservice.blogmanagement.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageConstants;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.request.VoteBlogRequest;
import com.se.hub.application.projectmanagementservice.blogmanagement.dto.response.BlogVoteStatsResponse;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.BlogVote;
import com.se.hub.application.projectmanagementservice.blogmanagement.enumeration.VoteType;
import com.se.hub.application.projectmanagementservice.blogmanagement.exception.BlogErrorCode;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogRepository;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogVoteRepository;
import com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogVoteService;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserUtilService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Deque;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.TimeUnit;

/**
 * Blog Vote Service Implementation.
 * 
 * Virtual Thread Best Practice: All methods use synchronous blocking I/O operations.
 * Virtual threads automatically yield during database queries, allowing high concurrency
 * without blocking platform threads. This approach is simpler and more performant than
 * using CompletableFuture wrappers.
 */
@Service
@Slf4j
public class BlogVoteServiceImpl implements BlogVoteService {
    
    private final BlogVoteRepository blogVoteRepository;
    private final BlogRepository blogRepository;
    private final UserUtilService userUtilService;
    private final com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogService blogService;
    private final UserStatsService userStatsService;
    
    private static final int MAX_VOTES_PER_MINUTE_PER_USER = BlogMessageConstants.MAX_VOTES_PER_MINUTE_PER_USER;
    private final Cache<String, UserRateLimit> userRateLimitCache;
    
    public BlogVoteServiceImpl(
            BlogVoteRepository blogVoteRepository,
            BlogRepository blogRepository,
            UserUtilService userUtilService,
            @Lazy com.se.hub.application.projectmanagementservice.blogmanagement.service.BlogService blogService,
            UserStatsService userStatsService) {
        this.blogVoteRepository = blogVoteRepository;
        this.blogRepository = blogRepository;
        this.userUtilService = userUtilService;
        this.blogService = blogService;
        this.userStatsService = userStatsService;
        this.userRateLimitCache = Caffeine.newBuilder()
                .expireAfterAccess(BlogMessageConstants.VOTE_RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(BlogMessageConstants.VOTE_RATE_LIMIT_CACHE_MAX_SIZE)
                .build();
    }
    
    /**
     * Vote on a blog (upvote or downvote).
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     * The synchronous approach is preferred over async patterns with virtual threads.
     */
    @Override
    @Transactional
    public BlogVoteStatsResponse voteBlog(String blogId, VoteBlogRequest request) {
        log.info("Processing vote request for blog {}", blogId);
        
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        log.debug("Vote request detail - type: {}, userId: {}", request.getVoteType(), currentUser.getId());
        
        // Check rate limit before processing vote
        checkRateLimit(currentUser.getId());
        
        // Blocking I/O - virtual thread yields here
        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(() -> {
                    log.error("Blog not found with ID {}", blogId);
                    return BlogErrorCode.BLOG_NOT_FOUND.toException(blogId);
                });
        log.debug("Blog found: {}", blog.getTitle());
        
        // Blocking I/O with pessimistic lock - virtual thread yields here
        // Use pessimistic locking to prevent race conditions
        Optional<BlogVote> existingVote = blogVoteRepository.findByBlogAndUserWithLock(blogId, currentUser.getId());
        log.debug("Existing vote present: {}", existingVote.isPresent());
        
        if (existingVote.isPresent()) {
            BlogVote vote = existingVote.get();
            log.debug("Existing vote type: {}", vote.getVoteType());
            
            if (vote.getVoteType() == request.getVoteType()) {
                // Same vote type, remove vote (toggle off)
                log.debug("Same vote type detected - removing vote");
                
                // Nếu là UP vote (like) thì trừ point của blog owner
                if (vote.getVoteType() == VoteType.UP) {
                    String blogOwnerId = blog.getUser().getId();
                    // Blocking I/O - virtual thread yields here
                    userStatsService.decrementPoints(blogOwnerId, 1);
                    log.debug("Decreased 1 point for blog owner {}", blogOwnerId);
                }
                
                // Blocking I/O - virtual thread yields here
                blogVoteRepository.delete(vote);
                // Blocking I/O - virtual thread yields here (atomic UPDATE query)
                // Atomically decrement react count (removing 1 vote)
                blogRepository.incrementReactCount(blogId, -1);
                return getVoteStats(blogId);
            } else {
                // Different vote type, update vote
                log.debug("Updating vote from {} to {}", vote.getVoteType(), request.getVoteType());
                
                // Xử lý thay đổi points khi chuyển vote type
                String blogOwnerId = blog.getUser().getId();
                if (vote.getVoteType() == VoteType.UP && request.getVoteType() == VoteType.DOWN) {
                    // Từ UP sang DOWN: trừ 1 point
                    // Blocking I/O - virtual thread yields here
                    userStatsService.decrementPoints(blogOwnerId, 1);
                    log.debug("Decreased 1 point for blog owner {} when changing from UP to DOWN", blogOwnerId);
                } else if (vote.getVoteType() == VoteType.DOWN && request.getVoteType() == VoteType.UP) {
                    // Từ DOWN sang UP: cộng 1 point
                    // Blocking I/O - virtual thread yields here
                    userStatsService.incrementPoints(blogOwnerId, 1);
                    log.debug("Increased 1 point for blog owner {} when changing from DOWN to UP", blogOwnerId);
                }
                
                vote.setVoteType(request.getVoteType());
                // Blocking I/O - virtual thread yields here
                blogVoteRepository.save(vote);
                // React count doesn't change when changing vote type (one removed, one added)
            }
        } else {
            // New vote
            log.debug("Creating new vote entry");
            
            // Nếu vote mới là UP (like) thì cộng point cho blog owner
            if (request.getVoteType() == VoteType.UP) {
                String blogOwnerId = blog.getUser().getId();
                // Blocking I/O - virtual thread yields here
                userStatsService.incrementPoints(blogOwnerId, 1);
                log.debug("Increased 1 point for blog owner {}", blogOwnerId);
            }
            
            BlogVote newVote = new BlogVote();
            newVote.setBlog(blog);
            newVote.setUser(currentUser);
            newVote.setVoteType(request.getVoteType());
            // Blocking I/O - virtual thread yields here
            BlogVote savedVote = blogVoteRepository.save(newVote);
            log.debug("New vote saved with ID {}", savedVote.getId());
            // Blocking I/O - virtual thread yields here (atomic UPDATE query)
            // Atomically increment react count (adding 1 vote)
            blogRepository.incrementReactCount(blogId, 1);
        }
        
        // Blocking I/O - virtual thread yields here
        BlogVoteStatsResponse stats = getVoteStats(blogId);
        log.info("Vote request processed for blog {}", blogId);
        log.debug("Vote stats - upvotes: {}, downvotes: {}, user vote: {}", 
                stats.getUpvoteCount(), stats.getDownvoteCount(), stats.getUserVote());
        
        return stats;
    }
    
    /**
     * Remove vote from a blog.
     * 
     * Virtual Thread Best Practice: Uses @Transactional with synchronous blocking I/O operations.
     * Virtual threads yield during each database operation, enabling high concurrency.
     */
    @Override
    @Transactional
    public void unvoteBlog(String blogId) {
        log.info("Processing unvote request for blog {}", blogId);
        
        // Blocking I/O - virtual thread yields here
        User currentUser = userUtilService.getCurrentUser();
        log.debug("Unvote request detail - userId: {}", currentUser.getId());
        
        // Check rate limit before processing unvote
        checkRateLimit(currentUser.getId());
        
        // Blocking I/O - virtual thread yields here
        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(() -> BlogErrorCode.BLOG_NOT_FOUND.toException(blogId));
        
        // Blocking I/O with pessimistic lock - virtual thread yields here
        // Use pessimistic locking to prevent race conditions
        Optional<BlogVote> existingVote = blogVoteRepository.findByBlogAndUserWithLock(blogId, currentUser.getId());
        if (existingVote.isPresent() && existingVote.get().getVoteType() == VoteType.UP) {
            // Nếu là UP vote thì trừ point của blog owner
            String blogOwnerId = blog.getUser().getId();
            // Blocking I/O - virtual thread yields here
            userStatsService.decrementPoints(blogOwnerId, 1);
            log.debug("Decreased 1 point for blog owner {} on unvote", blogOwnerId);
        }
        
        // Blocking I/O - virtual thread yields here
        blogVoteRepository.deleteByBlogAndUser(blog, currentUser);
        
        // Blocking I/O - virtual thread yields here (atomic UPDATE query)
        // Atomically decrement react count (removing 1 vote)
        blogRepository.incrementReactCount(blogId, -1);
    }
    
    /**
     * Get vote statistics for a blog.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * The virtual thread yields during database queries, allowing other requests
     * to be processed concurrently without blocking platform threads.
     */
    @Override
    public BlogVoteStatsResponse getVoteStats(String blogId) {
        log.debug("Getting vote stats for blog {}", blogId);
        
        // Blocking I/O - virtual thread yields here
        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(() -> BlogErrorCode.BLOG_NOT_FOUND.toException(blogId));
        
        // Blocking I/O - virtual thread yields here
        long upvoteCount = blogVoteRepository.countByBlogAndVoteType(blog, VoteType.UP);
        // Blocking I/O - virtual thread yields here
        long downvoteCount = blogVoteRepository.countByBlogAndVoteType(blog, VoteType.DOWN);
        log.debug("Vote counts - Upvotes: {}, Downvotes: {}", upvoteCount, downvoteCount);
        
        VoteType userVote = null;
        try {
            // Blocking I/O - virtual thread yields here
            User currentUser = userUtilService.getCurrentUser();
            log.debug("Checking user vote for user {}", currentUser.getId());
            // Blocking I/O - virtual thread yields here
            Optional<BlogVote> existingVote = blogVoteRepository.findByBlogAndUser(blog, currentUser);
            if (existingVote.isPresent()) {
                userVote = existingVote.get().getVoteType();
                log.debug("User has voted: {}", userVote);
            } else {
                log.debug("User has not voted");
            }
        } catch (Exception e) {
            log.debug("User not logged in, userVote remains null");
        }
        
        BlogVoteStatsResponse response = new BlogVoteStatsResponse();
        response.setUpvoteCount(upvoteCount);
        response.setDownvoteCount(downvoteCount);
        response.setUserVote(userVote);
        return response;
    }
    
    /**
     * Check và áp dụng rate limit cho thao tác vote theo cửa sổ trượt 1 phút.
     */
    private void checkRateLimit(String userId) {
        UserRateLimit rateLimit = userRateLimitCache.get(userId, key -> new UserRateLimit());
        
        Instant now = Instant.now();
        Instant windowStart = now.minus(Duration.ofMinutes(BlogMessageConstants.VOTE_RATE_LIMIT_WINDOW_MINUTES));
        Deque<Instant> voteTimes = rateLimit.getVoteTimes();
        
        Instant oldest = voteTimes.peekFirst();
        while (oldest != null && oldest.isBefore(windowStart)) {
            voteTimes.pollFirst();
            oldest = voteTimes.peekFirst();
        }
        
        if (voteTimes.size() >= MAX_VOTES_PER_MINUTE_PER_USER) {
            throw BlogErrorCode.RATE_LIMIT_EXCEEDED.toException(MAX_VOTES_PER_MINUTE_PER_USER);
        }
        
        voteTimes.offerLast(now);
    }
    
    private static class UserRateLimit {
        private final Deque<Instant> voteTimes = new ConcurrentLinkedDeque<>();

        Deque<Instant> getVoteTimes() {
            return voteTimes;
        }
    }
}
