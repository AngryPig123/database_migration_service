package com.dms.interfaceweb.viewmodel;

import java.time.Instant;

public record MigrationView(
        Long id,
        Long changeRequestId,
        String requestNo,
        String flywayVersion,
        String flywayDescription,
        String fileName,
        String fileChecksum,
        String migrationStatus,
        String executionStatus,
        Instant generatedAt,
        String generatedBy,
        boolean immutableFlag
) {
}
