package com.dms.domain.policy.entity;

import com.dms.common.jpa.BaseAuditEntity;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "approval_policies")
public class ApprovalPolicy extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id", nullable = false)
    private ProjectEnvironment environment;

    @Column(nullable = false)
    private Integer minReviewerCount = 1;

    @Column(nullable = false)
    private boolean approverRequired = true;

    @Column(nullable = false)
    private boolean prohibitSelfApproval = true;

    @Column(nullable = false)
    private boolean allowDml = false;

    @Column(nullable = false)
    private boolean allowMultiStatement = false;

    @Column(columnDefinition = "text")
    private String forbiddenPatterns;

    @Column(nullable = false)
    private boolean active = true;

    private Instant effectiveFrom;
    private Instant effectiveTo;

    public boolean isProhibitSelfApproval() {
        return prohibitSelfApproval;
    }
}
