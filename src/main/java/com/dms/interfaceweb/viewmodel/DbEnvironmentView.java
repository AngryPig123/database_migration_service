package com.dms.interfaceweb.viewmodel;

public record DbEnvironmentView(
        Long id,
        Long projectId,
        String projectCode,
        String code,
        String name,
        String dbType,
        String host,
        Integer port,
        String dbName,
        String username,
        String description,
        String useYn
) {
}
