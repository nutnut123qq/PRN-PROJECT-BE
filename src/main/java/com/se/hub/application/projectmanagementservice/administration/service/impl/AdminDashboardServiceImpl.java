package com.se.hub.application.projectmanagementservice.administration.service.impl;

import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminBlogResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminUserResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.DashboardStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.mapper.AdminBlogMapper;
import com.se.hub.application.projectmanagementservice.administration.mapper.AdminUserMapper;
import com.se.hub.application.projectmanagementservice.administration.service.AdminDashboardService;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.enumration.UserStatus;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final BlogRepository blogRepository;
    private final AdminUserMapper adminUserMapper;
    private final AdminBlogMapper adminBlogMapper;

    @Override
    public DashboardStatsResponse getDashboardStats() {
        // Overview statistics
        long totalUsers = userRepository.count();
        long totalBlogs = blogRepository.count();
        
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Specification<User> activeUsersSpec = (root, query, cb) ->
                cb.and(
                        cb.equal(root.get("status"), UserStatus.ACTIVE),
                        cb.greaterThanOrEqualTo(root.get("updatedDate"), todayStart)
                );
        long activeUsersToday = userRepository.count(activeUsersSpec);
        
        Specification<Blog> blogsTodaySpec = (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdDate"), todayStart);
        long blogsToday = blogRepository.count(blogsTodaySpec);

        DashboardStatsResponse.OverviewStats overview = DashboardStatsResponse.OverviewStats.builder()
                .totalUsers(totalUsers)
                .totalBlogs(totalBlogs)
                .totalComments(0L) // Will be implemented when Comment repository is available
                .activeUsersToday(activeUsersToday)
                .pendingReports(0L) // Will be implemented when Report repository is available
                .blogsToday(blogsToday)
                .build();

        // Users growth chart (last 30 days)
        List<DashboardStatsResponse.ChartDataPoint> usersGrowth = getUsersGrowthData(30);

        // Blogs per day chart (last 30 days)
        List<DashboardStatsResponse.ChartDataPoint> blogsPerDay = getBlogsPerDayData(30);

        // Recent users (last 10)
        List<User> recentUserEntities = userRepository.findAll(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdDate"))
        ).getContent();
        List<AdminUserResponse> recentUsers = adminUserMapper.toListResponse(recentUserEntities);

        // Recent blogs (last 10)
        List<Blog> recentBlogEntities = blogRepository.findAll(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdDate"))
        ).getContent();
        List<AdminBlogResponse> recentBlogs = adminBlogMapper.toListResponse(recentBlogEntities);

        return DashboardStatsResponse.builder()
                .overview(overview)
                .usersGrowth(usersGrowth)
                .blogsPerDay(blogsPerDay)
                .recentUsers(recentUsers)
                .recentBlogs(recentBlogs)
                .recentComments(new ArrayList<>()) // Will be implemented later
                .pendingReportsDetail(new ArrayList<>()) // Will be implemented later
                .build();
    }

    private List<DashboardStatsResponse.ChartDataPoint> getUsersGrowthData(int days) {
        List<DashboardStatsResponse.ChartDataPoint> data = new ArrayList<>();
        LocalDate endDate = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = endDate.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

            Specification<User> spec = (root, query, cb) ->
                    cb.and(
                            cb.greaterThanOrEqualTo(root.get("createdDate"), startOfDay),
                            cb.lessThan(root.get("createdDate"), endOfDay)
                    );
            long count = userRepository.count(spec);

            data.add(DashboardStatsResponse.ChartDataPoint.builder()
                    .date(date.toString())
                    .count(count)
                    .build());
        }

        return data;
    }

    private List<DashboardStatsResponse.ChartDataPoint> getBlogsPerDayData(int days) {
        List<DashboardStatsResponse.ChartDataPoint> data = new ArrayList<>();
        LocalDate endDate = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = endDate.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

            Specification<Blog> spec = (root, query, cb) ->
                    cb.and(
                            cb.greaterThanOrEqualTo(root.get("createdDate"), startOfDay),
                            cb.lessThan(root.get("createdDate"), endOfDay)
                    );
            long count = blogRepository.count(spec);

            data.add(DashboardStatsResponse.ChartDataPoint.builder()
                    .date(date.toString())
                    .count(count)
                    .build());
        }

        return data;
    }
}
