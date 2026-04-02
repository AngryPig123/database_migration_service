package com.dms.domain.approval.entity;

import com.dms.common.jpa.BaseAuditEntity;
import com.dms.domain.approval.entity.ApprovalStatus;
import com.dms.domain.change.entity.ChangeRequest;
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
@Table(name = "approval_histories")
public class ApprovalHistory extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "change_request_id", nullable = false)
    private ChangeRequest changeRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApprovalAction action;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApprovalStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApprovalStatus currentStatus;

    @Column(length = 500)
    private String comment;

    @Column(length = 1000)
    private String reason;

    @Column(nullable = false)
    private Instant actedAt;

    protected ApprovalHistory() {
    }

    public ApprovalHistory(ChangeRequest changeRequest, User actor, ApprovalAction action,
                           ApprovalStatus previousStatus, ApprovalStatus currentStatus,
                           String comment, String reason, Instant actedAt) {
        this.changeRequest = changeRequest;
        this.actor = actor;
        this.action = action;
        this.previousStatus = previousStatus;
        this.currentStatus = currentStatus;
        this.comment = comment;
        this.reason = reason;
        this.actedAt = actedAt;
    }

    public Long getId() {
        return super.getId();
    }

    public ApprovalAction getAction() {
        return action;
    }

    public ApprovalStatus getCurrentStatus() {
        return currentStatus;
    }

    public ApprovalStatus getPreviousStatus() {
        return previousStatus;
    }

    public String getComment() {
        return comment;
    }

    public String getReason() {
        return reason;
    }

    public Instant getActedAt() {
        return actedAt;
    }

    public User getActor() {
        return actor;
    }
}
