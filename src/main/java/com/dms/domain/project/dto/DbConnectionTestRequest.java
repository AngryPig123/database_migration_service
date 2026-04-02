package com.dms.domain.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DbConnectionTestRequest(
        @NotBlank String dbType,
        @NotBlank String host,
        @NotNull Integer port,
        @NotBlank String dbName,
        @NotBlank String username,
        @NotBlank String password
) {
}
