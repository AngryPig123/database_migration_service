package com.dms.api.dashboard;

import com.dms.common.api.ApiResponse;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.dashboard.dto.DashboardFilters;
import com.dms.domain.dashboard.dto.DashboardResponse;
import com.dms.domain.dashboard.service.DashboardService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    private final DashboardService dashboardService;
    private final AccessControlService accessControlService;

    public DashboardApiController(DashboardService dashboardService,
                                  AccessControlService accessControlService) {
        this.dashboardService = dashboardService;
        this.accessControlService = accessControlService;
    }

    @GetMapping
    public ApiResponse<DashboardResponse> getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long environmentId) {
        accessControlService.checkDashboardAccess(projectId, environmentId);
        return ApiResponse.success(dashboardService.getDashboard(new DashboardFilters(from, to, projectId, environmentId)));
    }
}
