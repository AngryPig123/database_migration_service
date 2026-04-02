package com.dms.domain.access.dto;

import com.dms.domain.access.entity.PermissionLevel;
import jakarta.validation.constraints.NotNull;

public record PermissionRequest(
        @NotNull Long projectId,
        Long environmentId,
        @NotNull PermissionLevel permissionLevel
) {
}
