package com.dms.domain.change.dto;

import com.dms.domain.approval.entity.ApprovalStatus;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.entity.ChangeType;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationStatus;
import com.dms.domain.review.entity.ReviewStatus;
import java.time.Instant;

public record ChangeRequestResponse(
        Long changeRequestId,
        String requestNo,
        Long projectId,
        Long environmentId,
        Long requesterId,
        String title,
        String description,
        ChangeType changeType,
        ChangeRequestStatus requestStatus,
        ReviewStatus reviewStatus,
        ApprovalStatus approvalStatus,
        MigrationStatus migrationStatus,
        ExecutionStatus executionStatus,
        String sqlContent,
        String rollbackPlan,
        String impactSummary,
        String ticketRef,
        Instant requestedAt,
        Instant createdAt
) {
}
