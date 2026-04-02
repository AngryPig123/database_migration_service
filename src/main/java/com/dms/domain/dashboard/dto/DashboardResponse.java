package com.dms.domain.dashboard.dto;

public record DashboardResponse(
        DashboardChartResponse projectTrend,
        DashboardChartResponse environmentTrend,
        DashboardChartResponse changeRequestTrend,
        DashboardChartResponse executionTrend
) {
}
