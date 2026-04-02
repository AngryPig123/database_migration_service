package com.dms.interfaceweb.admin;

import com.dms.domain.access.entity.PermissionLevel;
import jakarta.validation.constraints.NotNull;

public class PermissionForm {

    @NotNull
    private Long userId;

    @NotNull
    private Long projectId;

    private Long environmentId;

    @NotNull
    private PermissionLevel permissionLevel;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getEnvironmentId() {
        return environmentId;
    }

    public void setEnvironmentId(Long environmentId) {
        this.environmentId = environmentId;
    }

    public PermissionLevel getPermissionLevel() {
        return permissionLevel;
    }

    public void setPermissionLevel(PermissionLevel permissionLevel) {
        this.permissionLevel = permissionLevel;
    }
}
