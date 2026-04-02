package com.dms.domain.project.dto;

import jakarta.validation.constraints.NotBlank;

public record ProjectCreateRequest(
        @NotBlank String projectCode,
        @NotBlank String projectName,
        String description
) {
}
