package com.dms.interfaceweb.mapper;

import com.dms.domain.access.dto.PermissionResponse;
import com.dms.domain.change.dto.ChangeRequestResponse;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.execution.entity.ExecutionHistory;
import com.dms.domain.migration.entity.MigrationMapping;
import com.dms.domain.project.dto.DbEnvironmentResponse;
import com.dms.domain.project.dto.ProjectResponse;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.user.dto.UserResponse;
import com.dms.domain.user.entity.User;
import com.dms.interfaceweb.viewmodel.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
@Transactional
public class WebViewMapper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    public ProjectView toProjectView(Project project) {
        return new ProjectView(
                project.getId(),
                project.getCode(),
                project.getName(),
                project.getDescription(),
                project.getUseYn()
        );
    }

    public ProjectView toProjectView(ProjectResponse project) {
        return new ProjectView(
                project.projectId(),
                project.projectCode(),
                project.projectName(),
                project.description(),
                project.useYn()
        );
    }

    public DbEnvironmentView toDbEnvironmentView(ProjectEnvironment environment) {
        return new DbEnvironmentView(
                environment.getId(),
                environment.getProject().getId(),
                environment.getProject().getCode(),
                environment.getCode(),
                environment.getName(),
                environment.getDbType(),
                environment.getHost(),
                environment.getPort(),
                environment.getDbName(),
                environment.getUsername(),
                environment.getDescription(),
                environment.getUseYn()
        );
    }

    public DbEnvironmentView toDbEnvironmentView(DbEnvironmentResponse environment) {
        return new DbEnvironmentView(
                environment.environmentId(),
                environment.projectId(),
                null,
                environment.envCode(),
                environment.envName(),
                environment.dbType(),
                environment.host(),
                environment.port(),
                environment.dbName(),
                environment.username(),
                environment.description(),
                environment.useYn()
        );
    }

    public UserView toUserView(User user) {
        return new UserView(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getUseYn()
        );
    }

    public UserView toUserView(UserResponse user) {
        return new UserView(
                user.userId(),
                user.username(),
                user.displayName(),
                user.email(),
                user.useYn()
        );
    }

    public PermissionView toPermissionView(PermissionResponse permission) {
        return new PermissionView(
                permission.permissionId(),
                permission.userId(),
                permission.projectId(),
                permission.environmentId(),
                permission.permissionLevel().name(),
                permission.useYn()
        );
    }

    public ChangeRequestView toChangeRequestView(ChangeRequest changeRequest) {
        return new ChangeRequestView(
                changeRequest.getId(),
                changeRequest.getRequestNo(),
                changeRequest.getProject().getId(),
                changeRequest.getProject().getName(),
                changeRequest.getEnvironment().getId(),
                changeRequest.getEnvironment().getName(),
                changeRequest.getRequesterId(),
                changeRequest.getTitle(),
                changeRequest.getDescription(),
                changeRequest.getChangeType(),
                changeRequest.getStatus(),
                changeRequest.getReviewStatus(),
                changeRequest.getApprovalStatus(),
                changeRequest.getMigrationStatus(),
                changeRequest.getExecutionStatus(),
                changeRequest.getCurrentSql(),
                changeRequest.getRollbackPlan(),
                changeRequest.getImpactSummary(),
                changeRequest.getTicketRef(),
                changeRequest.getCreatedBy(),
                changeRequest.getCreatedAt(),
                changeRequest.getUpdatedAt(),
                changeRequest.getRequestedAt(),
                formatDateTime(changeRequest.getUpdatedAt()),
                formatDateTime(changeRequest.getRequestedAt())
        );
    }

    public ChangeRequestView toChangeRequestView(ChangeRequestResponse changeRequest) {
        return new ChangeRequestView(
                changeRequest.changeRequestId(),
                changeRequest.requestNo(),
                changeRequest.projectId(),
                null,
                changeRequest.environmentId(),
                null,
                changeRequest.requesterId(),
                changeRequest.title(),
                changeRequest.description(),
                changeRequest.changeType(),
                changeRequest.requestStatus(),
                changeRequest.reviewStatus(),
                changeRequest.approvalStatus(),
                changeRequest.migrationStatus(),
                changeRequest.executionStatus(),
                changeRequest.sqlContent(),
                changeRequest.rollbackPlan(),
                changeRequest.impactSummary(),
                changeRequest.ticketRef(),
                null,
                changeRequest.createdAt(),
                changeRequest.createdAt(),
                changeRequest.requestedAt(),
                formatDateTime(changeRequest.createdAt()),
                formatDateTime(changeRequest.requestedAt())
        );
    }

    private String formatDateTime(Instant value) {
        return value == null ? "-" : DATE_TIME_FORMATTER.format(value);
    }

    public MigrationView toMigrationView(MigrationMapping migration) {
        return new MigrationView(
                migration.getId(),
                migration.getChangeRequestId(),
                migration.getChangeRequest().getRequestNo(),
                migration.getFlywayVersion(),
                migration.getFlywayDescription(),
                migration.getFileName(),
                migration.getFileChecksum(),
                migration.getMigrationStatus().name(),
                migration.getChangeRequest().getExecutionStatus().name(),
                migration.getGeneratedAt(),
                migration.getGeneratedBy(),
                migration.isImmutableFlag()
        );
    }

    public ExecutionHistoryView toExecutionHistoryView(ExecutionHistory execution) {
        return new ExecutionHistoryView(
                execution.getId(),
                execution.getExecutionStatus().name(),
                execution.getExecutionType().name(),
                execution.getFlywayVersion(),
                execution.getFlywayDescription(),
                execution.getExecutedBy(),
                execution.getExecutedAt(),
                execution.isSuccess(),
                execution.getErrorCode(),
                execution.getErrorMessage(),
                execution.isDriftDetected(),
                execution.getEnvironment().getName()
        );
    }
}
