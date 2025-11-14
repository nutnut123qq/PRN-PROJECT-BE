package com.se.hub.application.projectmanagementservice.usermanagement.service;

import com.se.hub.application.projectmanagementservice.usermanagement.dto.response.UserInfoResponse;

public interface TokenService {
    UserInfoResponse getCurrentUserInfo();
}
