package com.se.hub.application.common.utils;

import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.UserConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * Utility class for JWT and authentication operations.
 * Provides methods to get current user information from SecurityContext.
 */
@Slf4j
@Component
public class JwtUtil {

    /**
     * Get current user ID from SecurityContext.
     * Username in UserDetails is now the user ID (from FTES token).
     * 
     * @return Current user ID
     * @throws AppException if user is not authenticated
     */
    public static String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            log.warn("No authenticated user found in SecurityContext");
            throw new AppException(UserConstant.TOKEN_INVALID_CODE, UserConstant.TOKEN_INVALID);
        }
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String userId = userDetails.getUsername(); // Username is now user ID in CustomUserDetailsService
        
        if (userId == null || userId.isEmpty()) {
            log.warn("User ID is null or empty in authentication principal");
            throw new AppException(UserConstant.TOKEN_INVALID_CODE, UserConstant.TOKEN_INVALID);
        }
        
        return userId;
    }

    /**
     * Get current user ID from SecurityContext (alias for getCurrentUserId).
     * Username in UserDetails is now the user ID (from FTES token).
     * 
     * @return Current user ID
     * @throws AppException if user is not authenticated
     * @deprecated Use getCurrentUserId() instead for clarity
     */
    @Deprecated
    public static String getCurrentUsername() {
        return getCurrentUserId();
    }

    /**
     * Check if current user has a specific role.
     * 
     * @param role Role to check (e.g., "ADMIN", "USER")
     * @return true if user has the role, false otherwise
     */
    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null) {
            return false;
        }
        
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role.toUpperCase()));
    }
}

