package com.dms.domain.review.dto;

import com.dms.domain.approval.entity.ApprovalStatus;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationStatus;
import com.dms.domain.review.entity.ReviewStatus;
import java.time.Instant;

public record ReviewListItemResponse(
        Long changeRequestId,
        String requestNo,
        String title,
        ChangeRequestStatus requestStatus,
        ReviewStatus reviewStatus,
        ApprovalStatus approvalStatus,
        MigrationStatus migrationStatus,
        ExecutionStatus executionStatus,
        Long projectId,
        String projectCode,
        String projectName,
        Long environmentId,
        String environmentCode,
        String environmentName,
        Long requesterId,
        String requesterUsername,
        String requesterDisplayName,
        Instant requestedAt,
        Instant updatedAt
) {
}
