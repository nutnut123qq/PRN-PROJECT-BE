package com.se.hub.application.projectmanagementservice.usermanagement.service.impl;

import com.se.hub.application.projectmanagementservice.usermanagement.dto.response.UserInfoResponse;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.service.TokenService;
import com.se.hub.application.projectmanagementservice.usermanagement.service.UserUtilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {
    
    private final UserUtilService userUtilService;
    
    @Override
    public UserInfoResponse getCurrentUserInfo() {
        User user = userUtilService.getCurrentUser();
        
        return UserInfoResponse.builder()
                .id(user.getId())
                .role(user.getRole() != null ? user.getRole().getName() : null)
                .status(user.getStatus().toString())
                .build();
    }
}
