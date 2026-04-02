package com.dms.domain.dashboard.dto;

import java.util.List;

public record DashboardChartResponse(
        List<String> labels,
        List<DashboardSeriesResponse> series
) {
}
