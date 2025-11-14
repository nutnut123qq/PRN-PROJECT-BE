package com.se.hub.application.projectmanagementservice.usermanagement.service;

import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.UserConstant;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserUtilService {
    private final UserRepository userRepository;

    /**
     * Get current user ID from security context
     * @return User ID or null
     */
    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            return ((UserDetails) authentication.getPrincipal()).getUsername(); // Username is now user ID
        }
        return null;
    }

    /**
     * Get current user from security context
     * @return Current user
     */
    public User getCurrentUser() {
        String userId = getCurrentUserId();
        if (userId == null) {
            throw new AppException(UserConstant.TOKEN_INVALID_CODE, UserConstant.TOKEN_INVALID);
        }
        
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new AppException(UserConstant.USER_NOT_FOUND_CODE, UserConstant.USER_NOT_FOUND);
        }
        
        return user.get();
    }

    /**
     * Get current user ID
     * @return Current user ID
     */
    public String getIdCurrentUser() {
        return getCurrentUserId();
    }
    
    /**
     * @deprecated Use getCurrentUserId() instead
     */
    @Deprecated
    public String getCurrentUsername() {
        return getCurrentUserId();
    }
}
