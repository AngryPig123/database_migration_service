package com.dms.domain.project.dto;

public record ProjectResponse(
        Long projectId,
        String projectCode,
        String projectName,
        String description,
        String useYn
) {
}
