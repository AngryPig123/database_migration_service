package com.dms.domain.execution.dto;

import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.execution.entity.ExecutionType;
import java.time.Instant;

public record ExecutionHistoryResponse(
        Long executionId,
        Long migrationId,
        Long changeRequestId,
        String requestNo,
        Long projectId,
        String projectCode,
        String projectName,
        Long environmentId,
        String environmentCode,
        String environmentName,
        String flywayVersion,
        String flywayDescription,
        ExecutionStatus executionStatus,
        ExecutionType executionType,
        String executedBy,
        Instant executedAt,
        boolean success,
        String errorCode,
        String errorMessage,
        boolean driftDetected
) {
}
