package com.dms.interfaceweb.viewmodel;

public record PermissionView(
        Long permissionId,
        Long userId,
        Long projectId,
        Long environmentId,
        String permissionLevel,
        String useYn
) {
}
