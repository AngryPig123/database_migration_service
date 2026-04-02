package com.dms.domain.execution.dto;

import java.util.List;

public record ExecutionDashboardDatasetResponse(
        String label,
        List<Long> data
) {
}
