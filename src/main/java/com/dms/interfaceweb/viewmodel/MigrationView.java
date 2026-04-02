package com.dms.interfaceweb.viewmodel;

import java.time.Instant;

public record MigrationView(
        Long id,
        Long changeRequestId,
        String flywayVersion,
        String flywayDescription,
        String fileName,
        String fileChecksum,
        String generatedStatus,
        Instant generatedAt,
        String generatedBy,
        boolean immutableFlag
) {
}
