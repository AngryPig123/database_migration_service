package com.dms.domain.execution.dto;

import java.util.List;

public record ExecutionDashboardResponse(
        List<String> labels,
        List<ExecutionDashboardDatasetResponse> datasets
) {
}
