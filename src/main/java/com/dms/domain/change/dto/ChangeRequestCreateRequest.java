package com.dms.domain.change.dto;

import com.dms.domain.change.entity.ChangeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeRequestCreateRequest(
        @NotNull Long projectId,
        @NotNull Long environmentId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotNull ChangeType changeType,
        @NotBlank String sqlContent,
        @Size(max = 4000) String rollbackPlan,
        @Size(max = 4000) String impactSummary,
        @Size(max = 100) String ticketRef,
        boolean submit
) {
}
