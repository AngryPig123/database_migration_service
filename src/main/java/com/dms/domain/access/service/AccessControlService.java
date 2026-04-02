package com.dms.domain.access.service;

import com.dms.common.error.AccessDeniedBusinessException;
import com.dms.common.security.SecurityUtils;
import com.dms.domain.access.entity.Permission;
import com.dms.domain.access.entity.PermissionLevel;
import com.dms.domain.access.repository.PermissionRepository;
import com.dms.domain.project.repository.ProjectEnvironmentRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AccessControlService {

    private final PermissionRepository permissionRepository;
    private final SecurityUtils securityUtils;
    private final ProjectEnvironmentRepository environmentRepository;

    public AccessControlService(PermissionRepository permissionRepository,
                                SecurityUtils securityUtils,
                                ProjectEnvironmentRepository environmentRepository) {
        this.permissionRepository = permissionRepository;
        this.securityUtils = securityUtils;
        this.environmentRepository = environmentRepository;
    }

    public void checkProjectRead(Long projectId) {
        if (isAdmin()) {
            return;
        }
        PermissionLevel level = findProjectLevel(projectId);
        if (level == null) {
            throw new AccessDeniedBusinessException("You do not have permission to read this project.");
        }
    }

    public void checkProjectWrite(Long projectId) {
        if (isAdmin()) {
            return;
        }
        PermissionLevel level = findProjectLevel(projectId);
        if (level == null || level == PermissionLevel.READ) {
            throw new AccessDeniedBusinessException("You do not have permission to modify this project.");
        }
    }

    public void checkEnvironmentRead(Long environmentId) {
        if (isAdmin()) {
            return;
        }
        PermissionLevel level = findEnvironmentLevel(environmentId);
        if (level == null) {
            throw new AccessDeniedBusinessException("You do not have permission to read this environment.");
        }
    }

    public void checkEnvironmentWrite(Long environmentId) {
        if (isAdmin()) {
            return;
        }
        PermissionLevel level = findEnvironmentLevel(environmentId);
        if (level == null || level == PermissionLevel.READ) {
            throw new AccessDeniedBusinessException("You do not have permission to modify this environment.");
        }
    }

    public void checkPermissionAdmin() {
        if (!isAdmin()) {
            throw new AccessDeniedBusinessException("You do not have permission to manage permissions.");
        }
    }

    public void checkReviewRead(Long environmentId) {
        checkEnvironmentRead(environmentId);
    }

    public void checkReviewAction(Long projectId, Long environmentId) {
        if (!hasReviewActionAccess(projectId, environmentId)) {
            throw new AccessDeniedBusinessException("Only reviewers with write access can change review status.");
        }
    }

    public void checkApprovalAction(Long projectId, Long environmentId) {
        if (!hasApprovalAccess(projectId, environmentId)) {
            throw new AccessDeniedBusinessException("Only approval administrators can approve or reject change requests.");
        }
    }

    public void checkMigrationExecution(Long projectId, Long environmentId) {
        if (!hasApprovalAccess(projectId, environmentId)) {
            throw new AccessDeniedBusinessException("Only approval administrators can execute migrations.");
        }
    }

    public void checkDashboardAccess(Long projectId, Long environmentId) {
        if (isAdmin()) {
            return;
        }
        if (environmentId != null) {
            checkEnvironmentRead(environmentId);
            return;
        }
        if (projectId != null) {
            checkProjectRead(projectId);
            return;
        }
        throw new AccessDeniedBusinessException("A scoped projectId or environmentId is required.");
    }

    public List<Long> readableProjectIds() {
        if (isAdmin()) {
            return List.of();
        }
        return currentPermissions().stream()
                .map(permission -> permission.getProject().getId())
                .distinct()
                .toList();
    }

    public String currentUsername() {
        return securityUtils.currentUsername();
    }

    public boolean isAdmin() {
        return securityUtils.hasRole("ADMIN");
    }

    public boolean canManagePermissions() {
        return isAdmin();
    }

    public boolean hasProjectWriteAccess(Long projectId) {
        if (isAdmin()) {
            return true;
        }
        PermissionLevel level = findProjectLevel(projectId);
        return level != null && level != PermissionLevel.READ;
    }

    public boolean hasEnvironmentWriteAccess(Long environmentId) {
        if (isAdmin()) {
            return true;
        }
        PermissionLevel level = findEnvironmentLevel(environmentId);
        return level != null && level != PermissionLevel.READ;
    }

    public boolean hasProjectReadAccess(Long projectId) {
        return isAdmin() || findProjectLevel(projectId) != null;
    }

    public boolean hasEnvironmentReadAccess(Long environmentId) {
        return isAdmin() || findEnvironmentLevel(environmentId) != null;
    }

    public boolean hasApprovalAccess(Long projectId, Long environmentId) {
        if (isAdmin()) {
            return true;
        }
        if (environmentId != null) {
            return findEnvironmentLevel(environmentId) == PermissionLevel.ADMIN;
        }
        if (projectId != null) {
            return findProjectLevel(projectId) == PermissionLevel.ADMIN;
        }
        return false;
    }

    public boolean hasReviewActionAccess(Long projectId, Long environmentId) {
        if (isAdmin()) {
            return true;
        }
        if (environmentId != null) {
            PermissionLevel level = findEnvironmentLevel(environmentId);
            return level == PermissionLevel.WRITE || level == PermissionLevel.ADMIN;
        }
        if (projectId != null) {
            PermissionLevel level = findProjectLevel(projectId);
            return level == PermissionLevel.WRITE || level == PermissionLevel.ADMIN;
        }
        return false;
    }

    private List<Permission> currentPermissions() {
        return permissionRepository.findByUserUsernameAndUseYn(securityUtils.currentUsername(), "Y");
    }

    private PermissionLevel findProjectLevel(Long projectId) {
        return currentPermissions().stream()
                .filter(permission -> permission.getProject().getId().equals(projectId))
                .map(Permission::getPermissionLevel)
                .max(Comparator.naturalOrder())
                .orElse(null);
    }

    private PermissionLevel findEnvironmentLevel(Long environmentId) {
        PermissionLevel environmentLevel = currentPermissions().stream()
                .filter(permission -> permission.getEnvironment() != null && permission.getEnvironment().getId().equals(environmentId))
                .map(Permission::getPermissionLevel)
                .max(Comparator.naturalOrder())
                .orElse(null);
        if (environmentLevel != null) {
            return environmentLevel;
        }
        return environmentRepository.findByIdAndUseYn(environmentId, "Y")
                .map(environment -> findProjectLevel(environment.getProject().getId()))
                .orElse(null);
    }
}
