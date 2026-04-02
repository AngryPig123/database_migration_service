package com.dms.domain.access.dto;

public record PermissionDuplicateCheckResponse(
        boolean duplicate,
        String message
) {
}
