package com.se.hub.application.projectmanagementservice.profilemanagement.dto.request;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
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
public class CreateUserStatsRequest {
    Profile profile;
}
