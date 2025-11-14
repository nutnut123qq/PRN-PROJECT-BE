package com.se.hub.application.projectmanagementservice.chatmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusResponse {
    private String userId;
    private Boolean isOnline;
    private Long timestamp;
}

