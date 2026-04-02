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

    private Instant generatedAt;

    @Column(length = 100)
    private String generatedBy;

    @Column(nullable = false)
    private boolean immutableFlag = true;

    protected MigrationMapping() {
    }

    public Long getId() {
        return super.getId();
    }

    public Long getChangeRequestId() {
        return changeRequest != null ? changeRequest.getId() : null;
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

    public String getFileChecksum() {
        return fileChecksum;
    }

    public MigrationGeneratedStatus getGeneratedStatus() {
        return generatedStatus;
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
}
