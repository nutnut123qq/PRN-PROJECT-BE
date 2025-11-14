package com.se.hub.application.projectmanagementservice.profilemanagement.entity;

import com.se.hub.application.common.constant.BaseFieldConstant;
import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.ProfileConstant;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserStatsValidationLimits;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserStatsValidationMessages;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true)
@jakarta.persistence.Table(name = "user_stats", indexes = {
    @jakarta.persistence.Index(name = "idx_user_stats_profile_id", columnList = "profile_id")
})
public class UserStats extends BaseEntity {
    @Min(value = UserStatsValidationLimits.POINTS_MIN,
            message = UserStatsValidationMessages.POINTS_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POINTS_MAX,
            message = UserStatsValidationMessages.POINTS_MAX_VALUE)
    int points;
    
    @Min(value = UserStatsValidationLimits.EXAMS_DONE_MIN,
            message = UserStatsValidationMessages.EXAMS_DONE_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.EXAMS_DONE_MAX,
            message = UserStatsValidationMessages.EXAMS_DONE_MAX_VALUE)
    int examsDone;
    
    @Min(value = UserStatsValidationLimits.COMMENT_COUNT_MIN,
            message = UserStatsValidationMessages.CMT_COUNT_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.COMMENT_COUNT_MAX,
            message = UserStatsValidationMessages.CMT_COUNT_MAX_VALUE)
    int cmtCount;
    
    @Min(value = UserStatsValidationLimits.DOCS_UPLOADED_MIN,
            message = UserStatsValidationMessages.DOCS_UPLOADED_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.DOCS_UPLOADED_MAX,
            message = UserStatsValidationMessages.DOCS_UPLOADED_MAX_VALUE)
    int docsUploaded;
    
    @Min(value = UserStatsValidationLimits.POSTS_UPLOADED_MIN,
            message = UserStatsValidationMessages.POSTS_UPLOADED_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POSTS_UPLOADED_MAX,
            message = UserStatsValidationMessages.POSTS_UPLOADED_MAX_VALUE)
    int postsUploaded;
    
    @Min(value = UserStatsValidationLimits.POSTS_SHARED_MIN,
            message = UserStatsValidationMessages.POST_SHARED_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POSTS_SHARED_MAX,
            message = UserStatsValidationMessages.POST_SHARED_MAX_VALUE)
    int postShared;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = ProfileConstant.PROFILE_ID, referencedColumnName = BaseFieldConstant.ID)
    @NotNull(message = UserStatsValidationMessages.PROFILE_NOT_NULL)
    Profile profile;
}
