package com.dms.interfaceweb.viewmodel;

import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.entity.ChangeType;
import java.time.Instant;

public record ChangeRequestView(
        Long id,
        String requestNo,
        Long projectId,
        String projectName,
        Long environmentId,
        String environmentName,
        Long requesterId,
        String title,
        String description,
        ChangeType changeType,
        ChangeRequestStatus status,
        String currentSql,
        String rollbackPlan,
        String impactSummary,
        String ticketRef,
        String createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant requestedAt,
        String updatedAtDisplay,
        String requestedAtDisplay
) {
}
