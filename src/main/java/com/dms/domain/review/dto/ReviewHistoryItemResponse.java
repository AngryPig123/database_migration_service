package com.dms.domain.review.dto;

import com.dms.domain.review.entity.ReviewType;
import java.time.Instant;

public record ReviewHistoryItemResponse(
        Long reviewId,
        Long reviewerId,
        String reviewerUsername,
        String reviewerDisplayName,
        ReviewType reviewType,
        String comment,
        Integer reviewedRevisionNo,
        Instant createdAt
) {
}
