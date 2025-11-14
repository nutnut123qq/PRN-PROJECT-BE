package com.se.hub.application.projectmanagementservice.profilemanagement.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * Contribution Activity Response DTO
 * Represents user's contribution activities grouped by day for a specific year
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ContributionActivityResponse {
    int year;
    int totalContributions;
    List<MonthActivity> months;
    List<String> colorLevels;
    
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class MonthActivity {
        String name; // "Jan", "Feb", etc.
        List<int[]> weeks; // Each week is an array of 7 integers [Mon, Tue, ..., Sun]
    }
}




