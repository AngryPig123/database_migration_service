package com.dms.domain.migration.dto;

import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.migration.entity.MigrationGeneratedStatus;
import java.time.Instant;

public record MigrationExecuteResponse(
        Long changeRequestId,
        String requestNo,
        Long migrationId,
        String flywayVersion,
        String fileName,
        String location,
        MigrationGeneratedStatus generatedStatus,
        Long executionId,
        ExecutionStatus executionStatus,
        Instant executedAt,
        String message
) {
}
