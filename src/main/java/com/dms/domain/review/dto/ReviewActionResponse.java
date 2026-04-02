package com.dms.domain.review.dto;

import com.dms.domain.review.entity.ReviewType;
import com.dms.domain.review.entity.ReviewStatus;
import java.time.Instant;

public record ReviewActionResponse(
        Long changeRequestId,
        String requestNo,
        ReviewType reviewType,
        ReviewStatus previousStatus,
        ReviewStatus currentStatus,
        Long actorId,
        String actorUsername,
        String actorDisplayName,
        String comment,
        Instant actedAt
) {
}
