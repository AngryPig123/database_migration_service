package com.dms.domain.change.dto;

import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.entity.ChangeType;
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
        ChangeRequestStatus status,
        String sqlContent,
        String rollbackPlan,
        String impactSummary,
        String ticketRef,
        Instant requestedAt,
        Instant createdAt
) {
}
