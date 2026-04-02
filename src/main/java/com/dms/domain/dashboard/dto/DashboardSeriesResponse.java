package com.dms.domain.dashboard.dto;

import java.util.List;

public record DashboardSeriesResponse(
        String name,
        List<Long> data
) {
}
