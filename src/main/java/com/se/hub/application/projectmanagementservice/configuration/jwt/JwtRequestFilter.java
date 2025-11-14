package com.se.hub.application.projectmanagementservice.configuration.jwt;

import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FtesUserInfoResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.FtesProfileService;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.StartDefinedRole;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.Role;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.enumration.UserStatus;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.RoleRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;


@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    private final CustomUserDetailsService userDetailsService;
    private final FtesTokenService ftesTokenService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EntityManager entityManager;
    private final TransactionTemplate transactionTemplate;
    private final FtesProfileService ftesProfileService;

    // Instance initializer block - ensures logger is initialized immediately after constructor
    {
        initializeLogger();
    }

    public JwtRequestFilter(CustomUserDetailsService userDetailsService,
                          FtesTokenService ftesTokenService,
                          UserRepository userRepository,
                          RoleRepository roleRepository,
                          EntityManager entityManager,
                          PlatformTransactionManager transactionManager,
                          FtesProfileService ftesProfileService) {
        this.userDetailsService = userDetailsService;
        this.ftesTokenService = ftesTokenService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.entityManager = entityManager;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.ftesProfileService = ftesProfileService;
        // Initialize logger again in constructor to ensure it's set after all fields are initialized
        initializeLogger();
    }

    /**
     * Initialize the logger field from GenericFilterBean using reflection.
     * This is necessary because when Spring Security adds the filter to its chain,
     * the filter initialization might not follow the normal servlet filter lifecycle,
     * causing the logger to be null when GenericFilterBean.init() tries to use it.
     */
    private synchronized void initializeLogger() {
        try {
            java.lang.reflect.Field loggerField = org.springframework.web.filter.GenericFilterBean.class.getDeclaredField("logger");
            loggerField.setAccessible(true);
            Object currentLogger = loggerField.get(this);
            if (currentLogger == null) {
                org.apache.commons.logging.Log logger = org.apache.commons.logging.LogFactory.getLog(getClass());
                loggerField.set(this, logger);
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // Reflection failed - this should not happen, but if it does,
            // super.initFilterBean() should handle it
            System.err.println("WARNING: Failed to initialize logger via reflection: " + e.getMessage());
        }
    }

    @Override
    protected void initFilterBean() throws ServletException {
        // CRITICAL: Initialize logger BEFORE calling super.initFilterBean()
        // GenericFilterBean.init() calls initFilterBean(), but may try to use logger before that.
        // By initializing here first, we ensure it's available.
        initializeLogger();
        super.initFilterBean();
    }

    @Override
    @Transactional
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // Skip JWT processing for OPTIONS requests (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        
        final String authorizationHeader = request.getHeader("Authorization");

        String userId = null;
        String ftesToken = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            ftesToken = authorizationHeader.substring(7);
            log.debug("Processing FTES token for request: {}", request.getRequestURI());
            try {
                // Validate FTES token
                if (ftesTokenService.validateFtesToken(ftesToken)) {
                    userId = ftesTokenService.extractUserIdFromFtesToken(ftesToken);
                    log.info("Successfully validated FTES token and extracted user ID: {}", userId);
                } else {
                    log.warn("FTES token validation failed for request: {}", request.getRequestURI());
                    // Check if token is expired for better error message
                    try {
                        if (ftesTokenService.isFtesTokenExpired(ftesToken)) {
                            log.warn("FTES token is expired");
                        } else {
                            log.warn("FTES token validation failed - invalid signature or format");
                        }
                    } catch (Exception e) {
                        log.warn("Could not check token expiration: {}", e.getMessage());
                    }
                }
            } catch (Exception e) {
                log.error("Failed to process FTES token for request {}: {}", 
                    request.getRequestURI(), e.getMessage(), e);
                userId = null;
            }
        } else if (authorizationHeader != null) {
            log.warn("Invalid authorization header format (should start with 'Bearer '): {}", 
                authorizationHeader.substring(0, Math.min(20, authorizationHeader.length())));
        }

        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                // Tìm user trong hệ thống, nếu chưa có thì tạo mới
                final String finalUserId = userId; // Make final for lambda usage
                Optional<User> userOpt = userRepository.findById(finalUserId);
                User user;
                
                if (userOpt.isEmpty()) {
                    // Tạo user mới - fetch role từ FTES API
                    log.info("Creating new user with ID: {}", finalUserId);
                    
                    // Fetch user info from FTES to get role
                    Role userRole;
                    try {
                        String authToken = "Bearer " + ftesToken;
                        FtesUserInfoResponse ftesUserInfo = ftesProfileService.getUserInfoFromFtes(authToken);
                        
                        // Map role from FTES: ADMIN -> ADMIN, others -> USER
                        String ftesRole = ftesUserInfo.getRole();
                        if (ftesRole != null && ftesRole.equalsIgnoreCase("ADMIN")) {
                            userRole = roleRepository.findByName(StartDefinedRole.ADMIN)
                                    .orElseThrow(() -> new RuntimeException("ADMIN role not found in database"));
                            log.info("User {} has ADMIN role in FTES, assigning ADMIN role", finalUserId);
                        } else {
                            userRole = roleRepository.findByName(StartDefinedRole.USER)
                                    .orElseThrow(() -> new RuntimeException("Default USER role not found in database"));
                            log.info("User {} has role {} in FTES, assigning USER role", finalUserId, ftesRole);
                        }
                    } catch (Exception e) {
                        log.warn("Failed to fetch user info from FTES for user {}: {}. Using default USER role", 
                                finalUserId, e.getMessage());
                        // Fallback to default USER role if FTES API call fails
                        userRole = roleRepository.findByName(StartDefinedRole.USER)
                                .orElseThrow(() -> new RuntimeException("Default USER role not found in database"));
                    }
                    
                    User newUser = User.builder()
                            .status(UserStatus.ACTIVE)
                            .role(userRole)
                            .build();
                    
                    // Set ID from external system using reflection (since @GeneratedValue prevents direct setting)
                    try {
                        java.lang.reflect.Field idField = com.se.hub.application.common.entity.BaseEntity.class.getDeclaredField("id");
                        idField.setAccessible(true);
                        idField.set(newUser, finalUserId);
                        log.debug("Set user ID via reflection: {}", finalUserId);
                    } catch (Exception e) {
                        log.error("Failed to set user ID: {}", e.getMessage());
                        throw new RuntimeException("Failed to create user with external ID", e);
                    }
                    
                    // Verify ID is set before saving
                    if (!finalUserId.equals(newUser.getId())) {
                        log.error("User ID mismatch! Expected: {}, Actual: {}", finalUserId, newUser.getId());
                        throw new RuntimeException("Failed to set user ID - ID mismatch");
                    }
                    
                    // Use native query to insert user with specific ID to bypass @GeneratedValue
                    // This ensures the ID from FTES token is preserved
                    // Wrap in transaction template to ensure transaction is active
                    final String userStatus = newUser.getStatus().name();
                    final String roleName = userRole.getName();
                    String insertSql = "INSERT INTO \"user\" (id, status, role_name, created_date, updated_date) " +
                                      "VALUES (:id, :status, :roleName, :createdDate, :updatedDate)";
                    
                    transactionTemplate.execute(status -> {
                        entityManager.createNativeQuery(insertSql)
                                .setParameter("id", finalUserId)
                                .setParameter("status", userStatus)
                                .setParameter("roleName", roleName)
                                .setParameter("createdDate", LocalDateTime.now())
                                .setParameter("updatedDate", LocalDateTime.now())
                                .executeUpdate();
                        entityManager.flush(); // Force immediate insert to database
                        log.debug("Inserted user with ID via native query: {}", finalUserId);
                        return null;
                    });
                    
                    // Refresh the user entity to load it from database
                    user = userRepository.findById(finalUserId)
                            .orElseThrow(() -> new RuntimeException("Failed to retrieve created user"));
                    
                    log.info("Created new user with ID: {} and role: {}", user.getId(), userRole.getName());
                } else {
                    user = userOpt.get();
                }
                
                // Kiểm tra user có ACTIVE không
                if (user.getStatus() != UserStatus.ACTIVE) {
                    log.warn("User {} is not ACTIVE, status: {}", finalUserId, user.getStatus());
                    chain.doFilter(request, response);
                    return;
                }
                
                // Load user details và set authentication
                UserDetails userDetails = this.userDetailsService.loadUserById(finalUserId);
                log.debug("Loaded user details for ID: {}, Authorities: {}", finalUserId, userDetails.getAuthorities());
                
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                log.debug("Authentication set for user ID: {}", finalUserId);
                
            } catch (Exception e) {
                log.error("Error processing FTES token for user ID: {}", userId != null ? userId : "unknown", e);
                // Don't set authentication, let it fail with 403
            }
        } else if (authorizationHeader != null && !authorizationHeader.startsWith("Bearer ")) {
            log.warn("Invalid authorization header format");
        }
        
        chain.doFilter(request, response);
    }
}
