package com.dms.domain.change.entity;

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
        this.status = ChangeRequestStatus.REQUESTED;
        this.requestedAt = Instant.now();
    }

    public void startReview() {
        this.status = ChangeRequestStatus.IN_REVIEW;
        this.reviewedAt = Instant.now();
    }

    public void requestChanges() {
        this.status = ChangeRequestStatus.CHANGES_REQUESTED;
        this.reviewedAt = Instant.now();
    }

    public void markReviewed() {
        this.status = ChangeRequestStatus.REVIEWED;
        this.reviewedAt = Instant.now();
    }

    public void approve() {
        this.status = ChangeRequestStatus.APPROVED;
        this.approvedAt = Instant.now();
    }

    public void reject() {
        this.status = ChangeRequestStatus.REJECTED;
        this.rejectedAt = Instant.now();
    }

    public void markGenerated() {
        this.status = ChangeRequestStatus.GENERATED;
    }

    public void markApplied() {
        this.status = ChangeRequestStatus.APPLIED;
    }

    public void markFailed() {
        this.status = ChangeRequestStatus.FAILED;
    }
}
