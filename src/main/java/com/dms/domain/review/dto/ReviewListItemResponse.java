package com.dms.domain.review.dto;

import com.dms.domain.change.entity.ChangeRequestStatus;
import java.time.Instant;

public record ReviewListItemResponse(
        Long changeRequestId,
        String requestNo,
        String title,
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
        Instant requestedAt,
        Instant updatedAt
) {
}
