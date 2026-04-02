package com.dms.domain.approval.dto;

import jakarta.validation.constraints.Size;

public record ApproveChangeRequestRequest(
        @Size(max = 500) String comment
) {
}
