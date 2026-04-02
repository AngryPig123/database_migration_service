package com.dms.domain.project.dto;

import jakarta.validation.constraints.NotBlank;

public record ProjectUpdateRequest(
        @NotBlank String projectName,
        String description
) {
}
