package com.dms.interfaceweb.viewmodel;

import java.time.Instant;

public record ExecutionHistoryView(
        Long id,
        String executionStatus,
        String executionType,
        String flywayVersion,
        String flywayDescription,
        String executedBy,
        Instant executedAt,
        boolean success,
        String errorCode,
        String errorMessage,
        boolean driftDetected,
        String environmentName
) {
}
