package com.dms.domain.permission.entity;

import com.dms.common.jpa.BaseAuditEntity;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.user.entity.Role;
import com.dms.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_project_env_permissions")
public class UserProjectEnvironmentPermission extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id", nullable = false)
    private ProjectEnvironment environment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean canCreate;

    @Column(nullable = false)
    private boolean canSubmit;

    @Column(nullable = false)
    private boolean canReview;

    @Column(nullable = false)
    private boolean canApprove;

    @Column(nullable = false)
    private boolean canViewMigration;

    @Column(nullable = false)
    private boolean active = true;

    public ProjectEnvironment getEnvironment() {
        return environment;
    }

    public Role getRole() {
        return role;
    }

    public boolean isCanCreate() {
        return canCreate;
    }

    public boolean isCanSubmit() {
        return canSubmit;
    }

    public boolean isCanReview() {
        return canReview;
    }

    public boolean isCanApprove() {
        return canApprove;
    }
}
