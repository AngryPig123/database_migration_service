package com.dms.domain.change.entity;

import com.dms.common.jpa.BaseEntity;
import com.dms.domain.approval.entity.ApprovalStatus;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.review.entity.ReviewStatus;
import com.dms.domain.user.entity.User;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationStatus;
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
@Table(name = "change_requests")
public class ChangeRequest extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String requestNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id", nullable = false)
    private ProjectEnvironment environment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ChangeType changeType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ChangeRequestStatus status = ChangeRequestStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReviewStatus reviewStatus = ReviewStatus.NOT_REQUESTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApprovalStatus approvalStatus = ApprovalStatus.NOT_REQUESTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MigrationStatus migrationStatus = MigrationStatus.NOT_READY;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExecutionStatus executionStatus = ExecutionStatus.NOT_STARTED;

    @Column(nullable = false, columnDefinition = "text")
    private String currentSql;

    @Column(nullable = false, length = 128)
    private String currentSqlHash;

    @Column(columnDefinition = "text")
    private String rollbackPlan;

    @Column(columnDefinition = "text")
    private String impactSummary;

    @Column(length = 100)
    private String ticketRef;

    private Instant requestedAt;
    private Instant reviewedAt;
    private Instant approvedAt;
    private Instant rejectedAt;

    protected ChangeRequest() {
    }

    public ChangeRequest(String requestNo, Project project, ProjectEnvironment environment, User requester,
                         String title, String description, ChangeType changeType, String currentSql,
                         String currentSqlHash, String rollbackPlan, String impactSummary, String ticketRef) {
        this.requestNo = requestNo;
        this.project = project;
        this.environment = environment;
        this.requester = requester;
        this.title = title;
        this.description = description;
        this.changeType = changeType;
        this.currentSql = currentSql;
        this.currentSqlHash = currentSqlHash;
        this.rollbackPlan = rollbackPlan;
        this.impactSummary = impactSummary;
        this.ticketRef = ticketRef;
    }

    public Long getId() {
        return super.getId();
    }

    public String getRequestNo() {
        return requestNo;
    }

    public Project getProject() {
        return project;
    }

    public ProjectEnvironment getEnvironment() {
        return environment;
    }

    public User getRequester() {
        return requester;
    }

    public Long getRequesterId() {
        return requester.getId();
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ChangeType getChangeType() {
        return changeType;
    }

    public ChangeRequestStatus getStatus() {
        return status;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public MigrationStatus getMigrationStatus() {
        return migrationStatus;
    }

    public ExecutionStatus getExecutionStatus() {
        return executionStatus;
    }

    public String getCurrentSql() {
        return currentSql;
    }

    public String getCurrentSqlHash() {
        return currentSqlHash;
    }

    public String getRollbackPlan() {
        return rollbackPlan;
    }

    public String getImpactSummary() {
        return impactSummary;
    }

    public String getTicketRef() {
        return ticketRef;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public Instant getRejectedAt() {
        return rejectedAt;
    }

    public void submit() {
        this.status = ChangeRequestStatus.SUBMITTED;
        this.reviewStatus = ReviewStatus.PENDING;
        this.approvalStatus = ApprovalStatus.NOT_REQUESTED;
        this.migrationStatus = MigrationStatus.NOT_READY;
        this.executionStatus = ExecutionStatus.NOT_STARTED;
        this.requestedAt = Instant.now();
    }

    public void startReview() {
        this.reviewStatus = ReviewStatus.IN_PROGRESS;
        this.reviewedAt = Instant.now();
    }

    public void requestChanges() {
        this.reviewStatus = ReviewStatus.REJECTED;
        this.approvalStatus = ApprovalStatus.NOT_REQUESTED;
        this.reviewedAt = Instant.now();
    }

    public void markReviewed() {
        this.reviewStatus = ReviewStatus.APPROVED;
        this.approvalStatus = ApprovalStatus.PENDING;
        this.reviewedAt = Instant.now();
    }

    public void approve() {
        this.approvalStatus = ApprovalStatus.APPROVED;
        this.migrationStatus = MigrationStatus.READY;
        this.approvedAt = Instant.now();
    }

    public void reject() {
        this.approvalStatus = ApprovalStatus.REJECTED;
        this.migrationStatus = MigrationStatus.NOT_READY;
        this.executionStatus = ExecutionStatus.NOT_STARTED;
        this.rejectedAt = Instant.now();
    }

    public void markMigrationExecuting() {
        this.migrationStatus = MigrationStatus.EXECUTING;
        this.executionStatus = ExecutionStatus.RUNNING;
    }

    public void markMigrationExecuted() {
        this.migrationStatus = MigrationStatus.EXECUTED;
        this.executionStatus = ExecutionStatus.SUCCESS;
    }

    public void markMigrationFailed() {
        this.migrationStatus = MigrationStatus.FAILED;
        this.executionStatus = ExecutionStatus.FAILED;
    }

    public void rejectExecution() {
        this.migrationStatus = MigrationStatus.REJECTED;
        this.executionStatus = ExecutionStatus.REJECTED;
    }

    public void cancel() {
        this.status = ChangeRequestStatus.CANCELLED;
        this.reviewStatus = ReviewStatus.NOT_REQUESTED;
        this.approvalStatus = ApprovalStatus.NOT_REQUESTED;
        this.migrationStatus = MigrationStatus.NOT_READY;
        this.executionStatus = ExecutionStatus.NOT_STARTED;
    }

    public boolean canStartReview() {
        return status == ChangeRequestStatus.SUBMITTED
                && (reviewStatus == ReviewStatus.PENDING || reviewStatus == ReviewStatus.REJECTED);
    }

    public boolean canRequestChanges() {
        return status == ChangeRequestStatus.SUBMITTED && reviewStatus == ReviewStatus.IN_PROGRESS;
    }

    public boolean canApproveReview() {
        return status == ChangeRequestStatus.SUBMITTED && reviewStatus == ReviewStatus.IN_PROGRESS;
    }

    public boolean canApproveApproval() {
        return status == ChangeRequestStatus.SUBMITTED && reviewStatus == ReviewStatus.APPROVED
                && approvalStatus == ApprovalStatus.PENDING;
    }

    public boolean canRejectApproval() {
        return canApproveApproval();
    }

    public boolean canExecuteMigration() {
        return status == ChangeRequestStatus.SUBMITTED
                && approvalStatus == ApprovalStatus.APPROVED
                && (migrationStatus == MigrationStatus.READY || migrationStatus == MigrationStatus.FAILED)
                && executionStatus != ExecutionStatus.REJECTED;
    }

    public boolean canRejectExecution() {
        return migrationStatus == MigrationStatus.FAILED && executionStatus == ExecutionStatus.FAILED;
    }
}
