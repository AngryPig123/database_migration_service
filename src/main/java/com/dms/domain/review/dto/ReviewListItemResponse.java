package com.dms.domain.review.dto;

import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.review.entity.ReviewType;
import java.time.Instant;

public record ReviewListItemResponse(
        Long changeRequestId,
        String requestNo,
        Long projectId,
        String projectCode,
        String projectName,
        Long environmentId,
        String environmentCode,
        String environmentName,
        Long requesterId,
        String requesterUsername,
        String requesterDisplayName,
        String title,
        ChangeRequestStatus status,
        int reviewCount,
        ReviewType lastReviewType,
        Instant lastReviewedAt,
        Instant createdAt
) {
}
