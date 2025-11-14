package com.se.hub.application.projectmanagementservice.profilemanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.AchievementValidationMessages;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserStatsValidationLimits;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@EqualsAndHashCode(callSuper = true)
public class Achievement extends BaseEntity {
    @NotNull(message = AchievementValidationMessages.ACHIEVEMENT_TYPE_NOT_NULL)
    String achievementType;
    @Min(value = UserStatsValidationLimits.EXAMS_DONE_MIN,
            message = AchievementValidationMessages.MIN_EXAMS_DONE_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.EXAMS_DONE_MAX,
            message = AchievementValidationMessages.MIN_EXAMS_DONE_MAX_VALUE)
    int minExamsDone;

    @Min(value = UserStatsValidationLimits.POINTS_MIN,
            message = AchievementValidationMessages.MIN_POINTS_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POINTS_MAX,
            message = AchievementValidationMessages.MIN_POINTS_MAX_VALUE)
    int minPoints;

    @Min(value = UserStatsValidationLimits.COMMENT_COUNT_MIN,
            message = AchievementValidationMessages.MIN_CMT_COUNT_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.COMMENT_COUNT_MAX,
            message = AchievementValidationMessages.MIN_CMT_COUNT_MAX_VALUE)
    int minCmtCount;

    @Min(value = UserStatsValidationLimits.DOCS_UPLOADED_MIN,
            message = AchievementValidationMessages.MIN_DOCS_UPLOADED_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.DOCS_UPLOADED_MAX,
            message = AchievementValidationMessages.MIN_DOCS_UPLOADED_MAX_VALUE)
    int minDocsUploaded;

    @Min(value = UserStatsValidationLimits.POSTS_UPLOADED_MIN,
            message = AchievementValidationMessages.MIN_POSTS_UPLOADED_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POSTS_UPLOADED_MAX,
            message = AchievementValidationMessages.MIN_POSTS_UPLOADED_MAX_VALUE)
    int minPostsUploaded;

    @Min(value = UserStatsValidationLimits.POSTS_SHARED_MIN,
            message = AchievementValidationMessages.MIN_POST_SHARED_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POSTS_SHARED_MAX,
            message = AchievementValidationMessages.MIN_POST_SHARED_MAX_VALUE)
    int minPostShared;
}
