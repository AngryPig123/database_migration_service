package com.dms.domain.access.dto;

import com.dms.domain.access.entity.PermissionLevel;

public record PermissionResponse(
        Long permissionId,
        Long userId,
        Long projectId,
        Long environmentId,
        PermissionLevel permissionLevel,
        String useYn
) {
}
