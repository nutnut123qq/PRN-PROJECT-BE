package com.se.hub.application.projectmanagementservice.blogmanagement.policy;

import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageConstants;
import com.se.hub.application.projectmanagementservice.blogmanagement.exception.BlogErrorCode;
import com.se.hub.application.projectmanagementservice.blogmanagement.entity.Blog;
import com.se.hub.application.projectmanagementservice.usermanagement.constant.StartDefinedRole;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class BlogApprovalPolicy {
    private static final Set<String> APPROVER_ROLES = Set.of(
            StartDefinedRole.ADMIN,
            StartDefinedRole.STAFF
    );

    public boolean resolveApprovalForCreate(User currentUser, Boolean requestedApproval) {
        if (!canManageApproval(currentUser)) {
            return BlogMessageConstants.DEFAULT_APPROVAL_STATE;
        }
        return requestedApproval != null ? requestedApproval : BlogMessageConstants.DEFAULT_APPROVAL_STATE;
    }

    public boolean resolveApprovalForUpdate(User currentUser, Blog blog, Boolean requestedApproval) {
        if (!canManageApproval(currentUser)) {
            if (requestedApproval != null && !requestedApproval.equals(blog.getIsApproved())) {
                throw BlogErrorCode.APPROVAL_FORBIDDEN.toException();
            }
            return blog.getIsApproved();
        }
        if (requestedApproval == null) {
            return blog.getIsApproved();
        }
        return requestedApproval;
    }

    private boolean canManageApproval(User currentUser) {
        if (currentUser == null || currentUser.getRole() == null) {
            return false;
        }
        String roleName = currentUser.getRole().getName();
        return roleName != null && APPROVER_ROLES.contains(roleName.toUpperCase());
    }
}

