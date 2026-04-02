package com.dms.domain.dashboard.dto;

import java.time.LocalDate;

public record DashboardFilters(
        LocalDate from,
        LocalDate to,
        Long projectId,
        Long environmentId
) {
}
