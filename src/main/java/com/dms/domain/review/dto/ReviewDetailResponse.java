package com.dms.domain.review.dto;

import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.entity.ChangeType;
import java.time.Instant;
import java.util.List;

public record ReviewDetailResponse(
        Long changeRequestId,
        String requestNo,
        String title,
        String description,
        ChangeType changeType,
        ChangeRequestStatus status,
        Long projectId,
        String projectCode,
        String projectName,
        Long environmentId,
        String environmentCode,
        String environmentName,
        Long requesterId,
        String requesterUsername,
        String requesterDisplayName,
        String sqlContent,
        String rollbackPlan,
        String impactSummary,
        String ticketRef,
        Integer latestRevisionNo,
        String validationResult,
        Instant requestedAt,
        Instant reviewedAt,
        Instant approvedAt,
        Instant rejectedAt,
        Instant createdAt,
        boolean canStartReview,
        boolean canRequestChanges,
        boolean canCompleteReview,
        String reviewActionBlockedReason,
        boolean canApprove,
        boolean canReject,
        boolean selfApprovalTarget,
        boolean alreadyProcessed,
        String actionBlockedReason,
        List<ReviewHistoryItemResponse> reviews,
        List<ApprovalHistoryItemResponse> approvals
) {
}
