package com.dms.domain.permission.service;

import com.dms.domain.permission.entity.UserProjectEnvironmentPermission;
import com.dms.domain.permission.repository.UserProjectEnvironmentPermissionRepository;
import org.springframework.stereotype.Component;

@Component
public class PermissionChecker {

    private final UserProjectEnvironmentPermissionRepository permissionRepository;

    public PermissionChecker(UserProjectEnvironmentPermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    public boolean canCreate(Long userId, Long environmentId) {
        return find(userId, environmentId).map(UserProjectEnvironmentPermission::isCanCreate).orElse(false);
    }

    public boolean canSubmit(Long userId, Long environmentId) {
        return find(userId, environmentId).map(UserProjectEnvironmentPermission::isCanSubmit).orElse(false);
    }

    public boolean canReview(Long userId, Long environmentId) {
        return find(userId, environmentId).map(UserProjectEnvironmentPermission::isCanReview).orElse(false);
    }

    public boolean canApprove(Long userId, Long environmentId) {
        return find(userId, environmentId).map(UserProjectEnvironmentPermission::isCanApprove).orElse(false);
    }

    private java.util.Optional<UserProjectEnvironmentPermission> find(Long userId, Long environmentId) {
        return permissionRepository.findByUserIdAndEnvironmentIdAndActiveTrue(userId, environmentId);
    }
}
