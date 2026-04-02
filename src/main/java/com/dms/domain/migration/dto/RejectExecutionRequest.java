package com.dms.domain.migration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectExecutionRequest(
        @Size(max = 500)
        String comment,
        @NotBlank
        @Size(max = 1000)
        String reason
) {
}
