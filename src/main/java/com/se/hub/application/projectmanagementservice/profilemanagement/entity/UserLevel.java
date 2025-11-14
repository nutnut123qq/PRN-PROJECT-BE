package com.se.hub.application.projectmanagementservice.profilemanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserLevelValidationMessages;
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
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true)
public class UserLevel extends BaseEntity {
    @NotNull(message = UserLevelValidationMessages.LEVEL_NOT_NULL)
    String level;
    @Min(value = UserStatsValidationLimits.POINTS_MIN,
            message = UserLevelValidationMessages.MIN_POINTS_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POINTS_MAX,
            message = UserLevelValidationMessages.MIN_POINTS_MAX_VALUE)
    int minPoints;

    @Min(value = UserStatsValidationLimits.POINTS_MIN,
            message = UserLevelValidationMessages.MAX_POINTS_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POINTS_MAX,
            message = UserLevelValidationMessages.MAX_POINTS_MAX_VALUE)
    int maxPoints;
}
