package com.se.hub.application.projectmanagementservice.profilemanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserStatsDefaultValue;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserStats;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.ProfileRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.UserStatsRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateUserStatsRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.ContributionActivityResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserStatsService;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.BlogRepository;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.*;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserStatsServiceImpl implements UserStatsService {
    UserStatsRepository userStatsRepository;
    ProfileRepository profileRepository;
    BlogRepository blogRepository;


    @Override
    public UserStats createUserStats(CreateUserStatsRequest request) {
        Profile profile = request.getProfile();

        //validate profile exists
        if (!profileRepository.existsById(profile.getId())) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found");
        }

        //check if user stats already exists for this profile
        boolean userStatsExists = userStatsRepository.findByProfileId(profile.getId()).isPresent();
        if (userStatsExists) {
            throw new AppException(MessageCodeConstant.M028_EXISTED, MessageConstant.EXISTED);
        }

        //build user stats
        UserStats userStats = UserStats.builder()
                .points(UserStatsDefaultValue.POINTS)
                .examsDone(UserStatsDefaultValue.EXAMS_DONE)
                .cmtCount(UserStatsDefaultValue.COMMENT_COUNT)
                .docsUploaded(UserStatsDefaultValue.DOCS_UPLOADED)
                .postsUploaded(UserStatsDefaultValue.POSTS_UPLOADED)
                .postShared(UserStatsDefaultValue.POSTS_SHARED)
                .profile(profile)
                .build();

        //save user stats
        return userStatsRepository.save(userStats);
    }

    @Override
    public UserStats getUserStatsByProfileId(String profileId) {
        // check for profile existed
        if (!profileRepository.existsById(profileId)) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND);
        }
        return userStatsRepository.findByProfileId(profileId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }

    @Override
    public UserStats getUserStatsById(String id) {
        return userStatsRepository.findById(id)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }

    @Override
    public UserStats resetUserStatsByProfileId(String profileId) {
        // check for profile existed
        if (!profileRepository.existsById(profileId)) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND);
        }
        
        // get existing user stats
        UserStats existingUserStats = userStatsRepository.findByProfileId(profileId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
        
        // reset user stats to default values
        existingUserStats.setPoints(UserStatsDefaultValue.POINTS);
        existingUserStats.setExamsDone(UserStatsDefaultValue.EXAMS_DONE);
        existingUserStats.setCmtCount(UserStatsDefaultValue.COMMENT_COUNT);
        existingUserStats.setDocsUploaded(UserStatsDefaultValue.DOCS_UPLOADED);
        existingUserStats.setPostsUploaded(UserStatsDefaultValue.POSTS_UPLOADED);
        existingUserStats.setPostShared(UserStatsDefaultValue.POSTS_SHARED);

        return userStatsRepository.save(existingUserStats);
    }

    @Override
    @Transactional
    public UserStats incrementExamStats(String userId, int pointsToAdd) {
        log.info("Incrementing exam stats for userId: {}, pointsToAdd: {}", userId, pointsToAdd);
        
        // Use atomic operation to avoid race conditions
        userStatsRepository.incrementExamStats(userId, pointsToAdd);
        
        // Return updated stats
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Profile not found for userId: {}", userId);
                    return new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user");
                });
        
        return userStatsRepository.findByProfileId(profile.getId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "UserStats not found"));
    }

    @Override
    @Transactional
    public UserStats incrementCommentCount(String userId) {
        log.info("Incrementing comment count for userId: {}", userId);
        
        // Use atomic operation to avoid race conditions
        userStatsRepository.incrementCommentCount(userId);
        
        // Return updated stats
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Profile not found for userId: {}", userId);
                    return new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user");
                });
        
        return userStatsRepository.findByProfileId(profile.getId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "UserStats not found"));
    }

    @Override
    @Transactional
    public UserStats incrementPostsUploaded(String userId) {
        log.info("Incrementing posts uploaded for userId: {}", userId);
        
        // Use atomic operation to avoid race conditions
        userStatsRepository.incrementPostsUploaded(userId);
        
        // Return updated stats
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Profile not found for userId: {}", userId);
                    return new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user");
                });
        
        return userStatsRepository.findByProfileId(profile.getId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "UserStats not found"));
    }

    @Override
    @Transactional
    public UserStats incrementPoints(String userId, int pointsToAdd) {
        log.info("Incrementing points for userId: {}, pointsToAdd: {}", userId, pointsToAdd);
        
        // Use atomic operation to avoid race conditions
        userStatsRepository.incrementPoints(userId, pointsToAdd);
        
        // Return updated stats
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Profile not found for userId: {}", userId);
                    return new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user");
                });
        
        return userStatsRepository.findByProfileId(profile.getId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "UserStats not found"));
    }

    @Override
    public UserStats decrementPoints(String userId, int pointsToSubtract) {
        // Get profile by user ID
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user"));
        
        // Get user stats
        UserStats userStats = userStatsRepository.findByProfileId(profile.getId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "UserStats not found"));
        
        // Decrement points (không cho âm)
        int newPoints = Math.max(0, userStats.getPoints() - pointsToSubtract);
        userStats.setPoints(newPoints);
        
        return userStatsRepository.save(userStats);
    }

    @Override
    public UserStats decrementPostsUploaded(String userId) {
        // Get profile by user ID
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user"));
        
        // Get user stats
        UserStats userStats = userStatsRepository.findByProfileId(profile.getId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "UserStats not found"));
        
        // Decrement posts uploaded (không cho âm)
        int newPostsUploaded = Math.max(0, userStats.getPostsUploaded() - 1);
        userStats.setPostsUploaded(newPostsUploaded);
        
        return userStatsRepository.save(userStats);
    }

    @Override
    @Transactional
    public UserStats incrementExamsDoneOnly(String userId) {
        log.info("Incrementing examsDone only for userId: {}", userId);
        
        // Use atomic operation to avoid race conditions
        userStatsRepository.incrementExamsDone(userId);
        
        // Return updated stats
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Profile not found for userId: {}", userId);
                    return new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found for user");
                });
        
        return userStatsRepository.findByProfileId(profile.getId())
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "UserStats not found"));
    }

    @Override
    public ContributionActivityResponse getContributionActivities(String userId, int year) {
        log.info("Getting contribution activities for userId: {}, year: {}", userId, year);
        
        // 1. Calculate date range: from 5 months ago to today
        // This shows the last 5 months of activity
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusMonths(5);
        LocalDate endDate = today;
        java.time.LocalDateTime startDateTime = startDate.atStartOfDay();
        java.time.LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        
        // Query all approved blogs in the date range
        List<Blog> approvedBlogs = blogRepository.findByUserIdAndIsApprovedTrueAndDateRange(
            userId, startDateTime, endDateTime);
        
        // 2. Group by date (LocalDate, ignore time)
        Map<LocalDate, Integer> activitiesByDate = new HashMap<>();
        for (Blog blog : approvedBlogs) {
            LocalDate date = blog.getCreatedDate().toLocalDate();
            activitiesByDate.merge(date, 1, Integer::sum);
        }
        
        // 3. Calculate first Monday of the period (5 months ago)
        // For GitHub-style graph, start from the Monday of the week containing startDate
        DayOfWeek firstDayOfWeek = startDate.getDayOfWeek();
        // Calculate days to go back to Monday (Monday=1, Tuesday=2, ..., Sunday=7)
        // If Monday, no need to go back. Otherwise, go back (dayOfWeek - 1) days
        int daysToMonday = firstDayOfWeek == DayOfWeek.MONDAY ? 0 : 
                          firstDayOfWeek.getValue() - DayOfWeek.MONDAY.getValue();
        LocalDate firstMonday = startDate.minusDays(daysToMonday);
        
        // Calculate the last date we want to show (today)
        LocalDate targetEndDate = today;
        
        log.info("Date calculation - startDate: {}, today: {}, firstMonday: {}, targetEndDate: {}", 
                startDate, today, firstMonday, targetEndDate);
        
        // Calculate total days from firstMonday to targetEndDate (inclusive)
        long totalDays = java.time.temporal.ChronoUnit.DAYS.between(firstMonday, targetEndDate) + 1;
        
        // Calculate number of full weeks
        int fullWeeks = (int) (totalDays / 7);
        int totalWeeks = fullWeeks;
        
        // Check if there are remaining days after full weeks
        LocalDate lastWeekMonday = firstMonday.plusDays(fullWeeks * 7);
        log.info("Week calculation - totalDays: {}, fullWeeks: {}, lastWeekMonday: {}, targetEndDate: {}", 
                totalDays, fullWeeks, lastWeekMonday, targetEndDate);
        
        // Only add one more week if lastWeekMonday is strictly before targetEndDate
        // If lastWeekMonday equals targetEndDate, we already have enough weeks
        if (lastWeekMonday.isBefore(targetEndDate)) {
            // There are remaining days, add one more week
            totalWeeks++;
            log.info("Added extra week - totalWeeks: {}", totalWeeks);
        } else {
            log.info("No extra week needed - totalWeeks: {}", totalWeeks);
        }
        
        // 4. Create grid - we'll process weeks one by one to handle partial last week
        // 5. Group weeks by month
        // Each week belongs to the month where its Monday falls
        List<ContributionActivityResponse.MonthActivity> months = new ArrayList<>();
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", 
                               "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        
        Map<String, List<int[]>> monthWeeksMap = new LinkedHashMap<>();
        
        log.info("Creating weeks - totalWeeks: {}", totalWeeks);
        
        for (int week = 0; week < totalWeeks; week++) {
            LocalDate weekMonday = firstMonday.plusDays(week * 7);
            int monthValue = weekMonday.getMonthValue(); // 1-12
            String monthName = monthNames[monthValue - 1];
            
            // Determine how many days in this week
            // For the last week, calculate days from weekMonday to targetEndDate
            int daysInWeek;
            if (week == totalWeeks - 1) {
                // Last week: calculate actual days from Monday to targetEndDate
                long daysFromMonday = java.time.temporal.ChronoUnit.DAYS.between(weekMonday, targetEndDate) + 1;
                daysInWeek = (int) Math.min(daysFromMonday, 7);
                log.info("Last week {} - weekMonday: {}, targetEndDate: {}, daysInWeek: {}", 
                        week, weekMonday, targetEndDate, daysInWeek);
            } else {
                // Full week
                daysInWeek = 7;
            }
            
            // Create week array with only the days we need
            int[] weekArray = new int[daysInWeek];
            for (int day = 0; day < daysInWeek; day++) {
                LocalDate date = weekMonday.plusDays(day);
                // Only include dates up to targetEndDate
                if (!date.isAfter(targetEndDate)) {
                    int activities = activitiesByDate.getOrDefault(date, 0);
                    weekArray[day] = activities;
                } else {
                    weekArray[day] = 0;
                }
            }
            
            monthWeeksMap.computeIfAbsent(monthName, k -> new ArrayList<>()).add(weekArray);
        }
        
        log.info("Created weeks for months: {}", monthWeeksMap.keySet());
        
        // Convert map to list, maintaining order
        for (Map.Entry<String, List<int[]>> entry : monthWeeksMap.entrySet()) {
            ContributionActivityResponse.MonthActivity monthActivity = 
                ContributionActivityResponse.MonthActivity.builder()
                    .name(entry.getKey())
                    .weeks(entry.getValue())
                    .build();
            months.add(monthActivity);
        }
        
        // Only keep the last 5 months (most recent)
        // IMPORTANT: We must ensure all weeks up to targetEndDate are included
        log.info("Before filtering - Total months: {}, month names: {}, totalWeeks created: {}", 
                months.size(), months.stream().map(m -> m.getName()).toList(), totalWeeks);
        
        // Calculate which week index corresponds to 5 months ago
        LocalDate fiveMonthsAgoStart = today.minusMonths(5);
        DayOfWeek fiveMonthsAgoDayOfWeek = fiveMonthsAgoStart.getDayOfWeek();
        int daysToFiveMonthsAgoMonday = fiveMonthsAgoDayOfWeek == DayOfWeek.MONDAY ? 0 : 
                                       fiveMonthsAgoDayOfWeek.getValue() - DayOfWeek.MONDAY.getValue();
        LocalDate fiveMonthsAgoMonday = fiveMonthsAgoStart.minusDays(daysToFiveMonthsAgoMonday);
        
        // Calculate the week index for fiveMonthsAgoMonday
        long weeksFromStart = java.time.temporal.ChronoUnit.DAYS.between(firstMonday, fiveMonthsAgoMonday) / 7;
        int startWeekIndex = (int) weeksFromStart;
        
        log.info("Filtering - fiveMonthsAgoStart: {}, fiveMonthsAgoMonday: {}, startWeekIndex: {}, totalWeeks: {}", 
                fiveMonthsAgoStart, fiveMonthsAgoMonday, startWeekIndex, totalWeeks);
        
        // CRITICAL: Ensure we always include ALL weeks up to totalWeeks-1 (which includes targetEndDate)
        // Filter: keep only weeks from startWeekIndex to totalWeeks-1 (inclusive)
        Map<String, List<int[]>> filteredMonthWeeksMap = new LinkedHashMap<>();
        int currentWeekIndex = 0;
        
        log.info("Starting week filtering - startWeekIndex: {}, totalWeeks: {}, total months before filter: {}", 
                startWeekIndex, totalWeeks, months.size());
        
        for (ContributionActivityResponse.MonthActivity month : months) {
            List<int[]> monthWeeks = month.getWeeks();
            List<int[]> filteredWeeks = new ArrayList<>();
            
            for (int[] week : monthWeeks) {
                // Keep weeks from startWeekIndex to totalWeeks-1 (inclusive)
                // This ensures we include the last week that contains targetEndDate
                if (currentWeekIndex >= startWeekIndex && currentWeekIndex < totalWeeks) {
                    filteredWeeks.add(week);
                    log.debug("Keeping week {} for month {} (week index: {})", 
                            filteredWeeks.size(), month.getName(), currentWeekIndex);
                } else {
                    log.debug("Skipping week for month {} (week index: {}, not in range [{}, {}))", 
                            month.getName(), currentWeekIndex, startWeekIndex, totalWeeks);
                }
                currentWeekIndex++;
            }
            
            if (!filteredWeeks.isEmpty()) {
                // Use computeIfAbsent to merge weeks if month name already exists
                filteredMonthWeeksMap.computeIfAbsent(month.getName(), k -> new ArrayList<>()).addAll(filteredWeeks);
                log.info("Added {} weeks for month {} (total weeks in map for this month: {})", 
                        filteredWeeks.size(), month.getName(), 
                        filteredMonthWeeksMap.get(month.getName()).size());
            }
        }
        
        log.info("After week filtering - Filtered months: {}, total weeks collected: {}", 
                filteredMonthWeeksMap.keySet(),
                filteredMonthWeeksMap.values().stream().mapToInt(List::size).sum());
        
        // Convert back to list, maintaining order
        List<ContributionActivityResponse.MonthActivity> filteredMonths = new ArrayList<>();
        // Rebuild the list in the correct order by iterating through original months
        // Use a Set to track which months we've already added (to handle months that span across the boundary)
        Set<String> addedMonths = new HashSet<>();
        for (ContributionActivityResponse.MonthActivity month : months) {
            if (filteredMonthWeeksMap.containsKey(month.getName()) && !addedMonths.contains(month.getName())) {
                List<int[]> weeksForMonth = filteredMonthWeeksMap.get(month.getName());
                if (!weeksForMonth.isEmpty()) {
                    ContributionActivityResponse.MonthActivity monthActivity = 
                        ContributionActivityResponse.MonthActivity.builder()
                            .name(month.getName())
                            .weeks(weeksForMonth)
                            .build();
                    filteredMonths.add(monthActivity);
                    addedMonths.add(month.getName());
                    log.info("Added month {} with {} weeks to filtered list", month.getName(), weeksForMonth.size());
                }
            }
        }
        
        // CRITICAL: Verify we have all weeks - DO NOT filter by months if it causes us to lose weeks!
        // We need ALL weeks from startWeekIndex to totalWeeks-1 to ensure targetEndDate is included
        int weeksBeforeMonthFilter = filteredMonths.stream().mapToInt(m -> m.getWeeks().size()).sum();
        log.info("Weeks before month filtering: {}, Expected totalWeeks: {}", weeksBeforeMonthFilter, totalWeeks);
        
        // IMPORTANT: Keep ALL months that have weeks from startWeekIndex to totalWeeks-1
        // The frontend will handle displaying only the last 5 months for labels,
        // but we need all weeks to ensure accurate date calculation up to targetEndDate
        months = filteredMonths;
        
        // Verify: Calculate total weeks in final result
        int finalTotalWeeks = months.stream().mapToInt(m -> m.getWeeks().size()).sum();
        log.info("Final months: {}, Total weeks in result: {}, Expected totalWeeks: {}", 
                months.stream().map(m -> m.getName() + "(" + m.getWeeks().size() + " weeks)").toList(),
                finalTotalWeeks, totalWeeks);
        
        // CRITICAL CHECK: If finalTotalWeeks < totalWeeks, we've lost weeks!
        if (finalTotalWeeks < totalWeeks) {
            log.error("ERROR: Lost {} weeks! Expected {}, got {}. Rebuilding from filteredMonthWeeksMap to recover all weeks up to targetEndDate ({})", 
                    totalWeeks - finalTotalWeeks, totalWeeks, finalTotalWeeks, targetEndDate);
            
            // RECOVERY: Rebuild months from filteredMonthWeeksMap which has all weeks
            months = new ArrayList<>();
            for (Map.Entry<String, List<int[]>> entry : filteredMonthWeeksMap.entrySet()) {
                ContributionActivityResponse.MonthActivity monthActivity = 
                    ContributionActivityResponse.MonthActivity.builder()
                        .name(entry.getKey())
                        .weeks(entry.getValue())
                        .build();
                months.add(monthActivity);
            }
            
            // Recalculate after recovery
            finalTotalWeeks = months.stream().mapToInt(m -> m.getWeeks().size()).sum();
            log.info("After recovery - Final months: {}, Total weeks: {}", 
                    months.stream().map(m -> m.getName() + "(" + m.getWeeks().size() + " weeks)").toList(),
                    finalTotalWeeks);
            
            if (finalTotalWeeks != totalWeeks) {
                log.error("CRITICAL: Still missing weeks after recovery! Expected {}, got {}", totalWeeks, finalTotalWeeks);
            }
        }
        
        // 6. Calculate total contributions (only within the displayed date range)
        int totalContributions = activitiesByDate.entrySet().stream()
            .filter(entry -> {
                LocalDate date = entry.getKey();
                return !date.isBefore(startDate) && !date.isAfter(endDate);
            })
            .mapToInt(Map.Entry::getValue)
            .sum();
        
        // 7. Default color levels (GitHub style)
        List<String> colorLevels = Arrays.asList(
            "#ebedf0", // Gray for no activity (was black #161b22)
            "#0e4429", // Low
            "#006d32", // Medium
            "#26a641", // High
            "#39d353"  // Very high
        );
        
        return ContributionActivityResponse.builder()
            .year(year)
            .totalContributions(totalContributions)
            .months(months)
            .colorLevels(colorLevels)
            .build();
    }

}
