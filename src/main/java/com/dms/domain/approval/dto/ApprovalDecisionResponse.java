package com.dms.domain.approval.dto;

import com.dms.domain.approval.entity.ApprovalAction;
import com.dms.domain.change.entity.ChangeRequestStatus;
import java.time.Instant;

public record ApprovalDecisionResponse(
        Long changeRequestId,
        String requestNo,
        ApprovalAction action,
        ChangeRequestStatus previousStatus,
        ChangeRequestStatus currentStatus,
        Long actorId,
        String actorUsername,
        String actorDisplayName,
        String comment,
        String reason,
        Instant actedAt
) {
}
