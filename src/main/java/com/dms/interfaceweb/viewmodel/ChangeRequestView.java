package com.dms.interfaceweb.viewmodel;

import com.dms.domain.approval.entity.ApprovalStatus;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.entity.ChangeType;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationStatus;
import com.dms.domain.review.entity.ReviewStatus;
import java.time.Instant;

public record ChangeRequestView(
        Long id,
        String requestNo,
        Long projectId,
        String projectName,
        Long environmentId,
        String environmentName,
        Long requesterId,
        String title,
        String description,
        ChangeType changeType,
        ChangeRequestStatus requestStatus,
        ReviewStatus reviewStatus,
        ApprovalStatus approvalStatus,
        MigrationStatus migrationStatus,
        ExecutionStatus executionStatus,
        String currentSql,
        String rollbackPlan,
        String impactSummary,
        String ticketRef,
        String createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant requestedAt,
        String updatedAtDisplay,
        String requestedAtDisplay
) {
}
