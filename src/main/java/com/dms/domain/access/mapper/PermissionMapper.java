package com.dms.domain.access.mapper;

import com.dms.domain.access.dto.PermissionResponse;
import com.dms.domain.access.entity.Permission;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {

    public PermissionResponse toResponse(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getUser().getId(),
                permission.getProject().getId(),
                permission.getEnvironment() != null ? permission.getEnvironment().getId() : null,
                permission.getPermissionLevel(),
                permission.getUseYn()
        );
    }
}
