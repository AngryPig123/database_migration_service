package com.dms.domain.execution.entity;

import com.dms.common.jpa.BaseEntity;
import com.dms.domain.migration.entity.MigrationMapping;
import com.dms.domain.project.entity.ProjectEnvironment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "execution_histories")
public class ExecutionHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "migration_mapping_id", nullable = false)
    private MigrationMapping migrationMapping;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id", nullable = false)
    private ProjectEnvironment environment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExecutionStatus executionStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExecutionType executionType;

    private Integer flywayInstalledRank;

    @Column(length = 50)
    private String flywayVersion;

    @Column(length = 255)
    private String flywayDescription;

    @Column(length = 100)
    private String executedBy;

    private Instant executedAt;

    @Column(nullable = false)
    private boolean success;

    @Column(length = 50)
    private String errorCode;

    @Column(columnDefinition = "text")
    private String errorMessage;

    @Column(columnDefinition = "text")
    private String rawLog;

    @Column(nullable = false)
    private boolean driftDetected;

    @Column(columnDefinition = "text")
    private String driftSummary;

    protected ExecutionHistory() {
    }

    public ExecutionHistory(MigrationMapping migrationMapping, ProjectEnvironment environment, ExecutionStatus executionStatus,
                            ExecutionType executionType, String flywayVersion, String flywayDescription,
                            String executedBy, Instant executedAt, boolean success, String errorCode,
                            String errorMessage, String rawLog, boolean driftDetected, String driftSummary) {
        this.migrationMapping = migrationMapping;
        this.environment = environment;
        this.executionStatus = executionStatus;
        this.executionType = executionType;
        this.flywayVersion = flywayVersion;
        this.flywayDescription = flywayDescription;
        this.executedBy = executedBy;
        this.executedAt = executedAt;
        this.success = success;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.rawLog = rawLog;
        this.driftDetected = driftDetected;
        this.driftSummary = driftSummary;
    }

    public Long getId() {
        return super.getId();
    }

    public MigrationMapping getMigrationMapping() {
        return migrationMapping;
    }

    public ProjectEnvironment getEnvironment() {
        return environment;
    }

    public ExecutionStatus getExecutionStatus() {
        return executionStatus;
    }

    public ExecutionType getExecutionType() {
        return executionType;
    }

    public String getFlywayVersion() {
        return flywayVersion;
    }

    public String getFlywayDescription() {
        return flywayDescription;
    }

    public String getExecutedBy() {
        return executedBy;
    }

    public Instant getExecutedAt() {
        return executedAt;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isDriftDetected() {
        return driftDetected;
    }

    public void markRunning() {
        this.executionStatus = ExecutionStatus.RUNNING;
        this.executedAt = Instant.now();
        this.success = false;
    }

    public void markSuccess() {
        this.executionStatus = ExecutionStatus.SUCCESS;
        this.executedAt = Instant.now();
        this.success = true;
        this.errorCode = null;
        this.errorMessage = null;
    }

    public void markFailure(String errorCode, String errorMessage, String rawLog) {
        this.executionStatus = ExecutionStatus.FAILED;
        this.executedAt = Instant.now();
        this.success = false;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.rawLog = rawLog;
    }

    public void markRejected(String reason) {
        this.executionStatus = ExecutionStatus.REJECTED;
        this.executedAt = Instant.now();
        this.success = false;
        this.errorCode = "EXECUTION_REJECTED";
        this.errorMessage = reason;
        this.rawLog = null;
    }

    public void updateFlywayInstalledRank(Integer flywayInstalledRank) {
        this.flywayInstalledRank = flywayInstalledRank;
    }
}
