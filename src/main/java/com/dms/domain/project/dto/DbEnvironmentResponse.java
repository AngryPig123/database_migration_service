package com.dms.domain.project.dto;

public record DbEnvironmentResponse(
        Long environmentId,
        Long projectId,
        String envCode,
        String envName,
        String dbType,
        String host,
        Integer port,
        String dbName,
        String username,
        String description,
        String useYn
) {
}
