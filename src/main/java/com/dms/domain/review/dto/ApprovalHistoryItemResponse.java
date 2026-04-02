package com.dms.domain.review.dto;

import com.dms.domain.approval.entity.ApprovalAction;
import com.dms.domain.change.entity.ChangeRequestStatus;
import java.time.Instant;

public record ApprovalHistoryItemResponse(
        Long historyId,
        Long actorId,
        String actorUsername,
        String actorDisplayName,
        ApprovalAction action,
        ChangeRequestStatus previousStatus,
        ChangeRequestStatus currentStatus,
        String comment,
        String reason,
        Instant actedAt
) {
}
