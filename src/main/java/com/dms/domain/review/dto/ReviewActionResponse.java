package com.dms.domain.review.dto;

import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.review.entity.ReviewType;
import java.time.Instant;

public record ReviewActionResponse(
        Long changeRequestId,
        String requestNo,
        ReviewType reviewType,
        ChangeRequestStatus previousStatus,
        ChangeRequestStatus currentStatus,
        Long actorId,
        String actorUsername,
        String actorDisplayName,
        String comment,
        Instant actedAt
) {
}
