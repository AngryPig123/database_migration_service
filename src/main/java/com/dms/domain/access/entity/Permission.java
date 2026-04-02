package com.dms.domain.access.entity;

import com.dms.common.jpa.BaseEntity;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id")
    private ProjectEnvironment environment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PermissionLevel permissionLevel;

    protected Permission() {
    }

    public Permission(User user, Project project, ProjectEnvironment environment, PermissionLevel permissionLevel) {
        this.user = user;
        this.project = project;
        this.environment = environment;
        this.permissionLevel = permissionLevel;
    }

    public Long getId() {
        return super.getId();
    }

    public User getUser() {
        return user;
    }

    public Project getProject() {
        return project;
    }

    public ProjectEnvironment getEnvironment() {
        return environment;
    }

    public PermissionLevel getPermissionLevel() {
        return permissionLevel;
    }

    public void update(Project project, ProjectEnvironment environment, PermissionLevel permissionLevel) {
        this.project = project;
        this.environment = environment;
        this.permissionLevel = permissionLevel;
    }
}
