package com.dms.domain.project.dto;

public record DbConnectionTestResponse(
        Long environmentId,
        boolean success,
        String message,
        long elapsedMs,
        String errorCode
) {
}
