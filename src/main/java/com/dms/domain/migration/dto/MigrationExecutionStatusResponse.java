package com.dms.domain.migration.dto;

import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationStatus;
import java.time.Instant;

public record MigrationExecutionStatusResponse(
        Long changeRequestId,
        String requestNo,
        Long migrationId,
        String flywayVersion,
        String fileName,
        MigrationStatus migrationStatus,
        Long environmentId,
        String environmentCode,
        String environmentName,
        Long latestExecutionId,
        ExecutionStatus latestExecutionStatus,
        Instant latestExecutedAt,
        String latestErrorMessage,
        boolean canExecute,
        boolean canReject,
        String blockedReason
) {
}
