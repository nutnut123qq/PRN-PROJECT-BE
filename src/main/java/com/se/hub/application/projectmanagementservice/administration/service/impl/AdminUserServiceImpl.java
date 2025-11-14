package com.se.hub.application.projectmanagementservice.administration.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.administration.constant.AdminConstant;
import com.se.hub.application.projectmanagementservice.administration.dto.request.ChangeRoleRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.ChangeStatusRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.CreateUserRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.request.UpdateUserRequest;
import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminUserResponse;
import com.se.hub.application.projectmanagementservice.administration.dto.response.UserStatsResponse;
import com.se.hub.application.projectmanagementservice.administration.mapper.AdminUserMapper;
import com.se.hub.application.projectmanagementservice.administration.service.AdminUserService;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.Role;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.enumration.UserStatus;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.RoleRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.se.hub.application.common.constant.GlobalVariable.PAGE_SIZE_INDEX;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AdminUserResponse createUser(CreateUserRequest request) {
        // User creation is now handled automatically by FTES token authentication
        // Users are created when they first login with a valid FTES token
        throw new AppException(
                MessageCodeConstant.M008_BAD_REQUEST,
                "User creation is not supported. Users are automatically created when they login with FTES token."
        );
    }

    @Override
    @Transactional
    public AdminUserResponse updateUser(String id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.USER_NOT_FOUND
                ));

        // Email and password are no longer part of User entity
        // They are managed by the external FTES system
        // Only role and status can be updated, which should be done via changeUserRole and changeUserStatus endpoints

        User updatedUser = userRepository.save(user);
        return adminUserMapper.toResponse(updatedUser);
    }

    @Override
    public AdminUserResponse getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.USER_NOT_FOUND
                ));

        return adminUserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deleteUser(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.USER_NOT_FOUND
                ));

        userRepository.delete(user);
    }

    @Override
    public PagingResponse<AdminUserResponse> getAllUsers(
            String searchText,
            String role,
            String status,
            PagingRequest pagingRequest
    ) {
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search by user ID or profile email/fullName
            if (StringUtils.hasText(searchText)) {
                // Search by user ID
                Predicate idPredicate = cb.like(cb.lower(root.get("id")), "%" + searchText.toLowerCase() + "%");
                
                // Search by profile email or fullName (if profile exists)
                Predicate profileEmailPredicate = cb.like(
                    cb.lower(root.join("profile").get("email")), 
                    "%" + searchText.toLowerCase() + "%"
                );
                Predicate profileNamePredicate = cb.like(
                    cb.lower(root.join("profile").get("fullName")), 
                    "%" + searchText.toLowerCase() + "%"
                );
                
                // Combine search predicates with OR
                Predicate searchPredicate = cb.or(idPredicate, profileEmailPredicate, profileNamePredicate);
                predicates.add(searchPredicate);
            }

            // Filter by role
            if (StringUtils.hasText(role)) {
                predicates.add(cb.equal(root.get("role").get("name"), role));
            }

            // Filter by status
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), UserStatus.valueOf(status)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = pagingRequest.getSortRequest() != null 
            ? PagingUtil.createSort(pagingRequest)
            : Sort.by(Sort.Direction.DESC, "createdDate");
            
        PageRequest pageRequest = PageRequest.of(
                pagingRequest.getPage() - PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                sort
        );

        Page<User> page = userRepository.findAll(spec, pageRequest);
        List<AdminUserResponse> items = adminUserMapper.toListResponse(page.getContent());

        return new PagingResponse<>(
                items,
                pagingRequest,
                page.getTotalElements()
        );
    }

    @Override
    @Transactional
    public AdminUserResponse changeUserRole(String id, ChangeRoleRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.USER_NOT_FOUND
                ));

        Role role = roleRepository.findByName(request.getRoleName())
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        "Role not found"
                ));

        user.setRole(role);
        User updatedUser = userRepository.save(user);

        return adminUserMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public AdminUserResponse changeUserStatus(String id, ChangeStatusRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        AdminConstant.USER_NOT_FOUND
                ));

        user.setStatus(UserStatus.valueOf(request.getStatus()));
        User updatedUser = userRepository.save(user);

        return adminUserMapper.toResponse(updatedUser);
    }

    @Override
    public UserStatsResponse getUserStats() {
        long totalUsers = userRepository.count();
        
        // Count active users
        Specification<User> activeSpec = (root, query, cb) ->
                cb.equal(root.get("status"), UserStatus.ACTIVE);
        long activeUsers = userRepository.count(activeSpec);
        
        // Count banned users
        Specification<User> bannedSpec = (root, query, cb) ->
                cb.equal(root.get("status"), UserStatus.INACTIVE);
        long bannedUsers = userRepository.count(bannedSpec);

        // Count new users in last 7 days
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Specification<User> newUsersSpec = (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdDate"), sevenDaysAgo);
        long newUsersLast7Days = userRepository.count(newUsersSpec);

        // Count by roles
        Specification<User> adminSpec = (root, query, cb) ->
                cb.equal(root.get("role").get("name"), "ADMIN");
        long adminCount = userRepository.count(adminSpec);
        
        Specification<User> staffSpec = (root, query, cb) ->
                cb.equal(root.get("role").get("name"), "STAFF");
        long staffCount = userRepository.count(staffSpec);
        
        Specification<User> userSpec = (root, query, cb) ->
                cb.equal(root.get("role").get("name"), "USER");
        long userCount = userRepository.count(userSpec);

        return UserStatsResponse.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .bannedUsers(bannedUsers)
                .newUsersLast7Days(newUsersLast7Days)
                .adminCount(adminCount)
                .staffCount(staffCount)
                .userCount(userCount)
                .build();
    }
}
