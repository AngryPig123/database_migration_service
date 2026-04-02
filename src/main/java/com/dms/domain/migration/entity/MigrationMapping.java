package com.dms.domain.migration.entity;

import com.dms.common.jpa.BaseAuditEntity;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "migration_mappings")
public class MigrationMapping extends BaseAuditEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "change_request_id", nullable = false, unique = true)
    private ChangeRequest changeRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id", nullable = false)
    private ProjectEnvironment environment;

    @Column(nullable = false, unique = true, length = 50)
    private String flywayVersion;

    @Column(nullable = false, length = 255)
    private String flywayDescription;

    @Column(nullable = false, unique = true, length = 255)
    private String fileName;

    @Column(length = 500)
    private String filePath;

    @Column(nullable = false, length = 128)
    private String sqlHash;

    @Column(length = 128)
    private String fileChecksum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MigrationGeneratedStatus generatedStatus = MigrationGeneratedStatus.GENERATING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MigrationStatus migrationStatus = MigrationStatus.READY;

    private Instant generatedAt;

    @Column(length = 100)
    private String generatedBy;

    @Column(nullable = false)
    private boolean immutableFlag = true;

    protected MigrationMapping() {
    }

    public MigrationMapping(ChangeRequest changeRequest, Project project, ProjectEnvironment environment, String flywayVersion,
                            String flywayDescription, String fileName, String filePath, String sqlHash,
                            String fileChecksum, MigrationGeneratedStatus generatedStatus, Instant generatedAt,
                            String generatedBy) {
        this.changeRequest = changeRequest;
        this.project = project;
        this.environment = environment;
        this.flywayVersion = flywayVersion;
        this.flywayDescription = flywayDescription;
        this.fileName = fileName;
        this.filePath = filePath;
        this.sqlHash = sqlHash;
        this.fileChecksum = fileChecksum;
        this.generatedStatus = generatedStatus;
        this.generatedAt = generatedAt;
        this.generatedBy = generatedBy;
    }

    public Long getId() {
        return super.getId();
    }

    public ChangeRequest getChangeRequest() {
        return changeRequest;
    }

    public Long getChangeRequestId() {
        return changeRequest != null ? changeRequest.getId() : null;
    }

    public Project getProject() {
        return project;
    }

    public ProjectEnvironment getEnvironment() {
        return environment;
    }

    public String getFlywayVersion() {
        return flywayVersion;
    }

    public String getFlywayDescription() {
        return flywayDescription;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getSqlHash() {
        return sqlHash;
    }

    public String getFileChecksum() {
        return fileChecksum;
    }

    public MigrationGeneratedStatus getGeneratedStatus() {
        return generatedStatus;
    }

    public MigrationStatus getMigrationStatus() {
        return migrationStatus;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public boolean isImmutableFlag() {
        return immutableFlag;
    }

    public void markGenerated(String fileChecksum, String filePath, String generatedBy) {
        this.generatedStatus = MigrationGeneratedStatus.GENERATED;
        this.migrationStatus = MigrationStatus.READY;
        this.fileChecksum = fileChecksum;
        this.filePath = filePath;
        this.generatedBy = generatedBy;
        this.generatedAt = Instant.now();
    }

    public void markGenerationFailed(String generatedBy) {
        this.generatedStatus = MigrationGeneratedStatus.FAILED;
        this.migrationStatus = MigrationStatus.FAILED;
        this.generatedBy = generatedBy;
        this.generatedAt = Instant.now();
    }

    public void markExecuting() {
        this.migrationStatus = MigrationStatus.EXECUTING;
    }

    public void markExecuted() {
        this.migrationStatus = MigrationStatus.EXECUTED;
    }

    public void markExecutionFailed() {
        this.migrationStatus = MigrationStatus.FAILED;
    }

    public void rejectExecution() {
        this.migrationStatus = MigrationStatus.REJECTED;
    }
}
