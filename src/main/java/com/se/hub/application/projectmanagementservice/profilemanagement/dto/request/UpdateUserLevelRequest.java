package com.se.hub.application.projectmanagementservice.profilemanagement.dto.request;

import com.se.hub.application.common.anotation.TrimmedNotBlank;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserLevelValidationMessages;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserStatsValidationLimits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateUserLevelRequest {
    @TrimmedNotBlank(message = UserLevelValidationMessages.LEVEL_NOT_BLANK)
    String level;

    @Min(value = UserStatsValidationLimits.POINTS_MIN, message = UserLevelValidationMessages.MIN_POINTS_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POINTS_MAX, message = UserLevelValidationMessages.MIN_POINTS_MAX_VALUE)
    int minPoints;

    @Min(value = UserStatsValidationLimits.POINTS_MIN, message = UserLevelValidationMessages.MAX_POINTS_MIN_VALUE)
    @Max(value = UserStatsValidationLimits.POINTS_MAX, message = UserLevelValidationMessages.MAX_POINTS_MAX_VALUE)
    int maxPoints;
}
