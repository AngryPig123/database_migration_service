package com.dms.api.execution;

import com.dms.common.api.ApiResponse;
import com.dms.domain.execution.dto.ExecutionDashboardResponse;
import com.dms.domain.execution.dto.ExecutionHistoryResponse;
import com.dms.domain.execution.entity.ExecutionStatus;
import com.dms.domain.execution.service.ExecutionQueryService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/executions")
public class ExecutionApiController {

    private final ExecutionQueryService executionQueryService;

    public ExecutionApiController(ExecutionQueryService executionQueryService) {
        this.executionQueryService = executionQueryService;
    }

    @GetMapping
    public ApiResponse<List<ExecutionHistoryResponse>> list(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long environmentId,
            @RequestParam(required = false) ExecutionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.success(executionQueryService.findExecutions(projectId, environmentId, from, to, status));
    }

    @GetMapping("/dashboard")
    public ApiResponse<ExecutionDashboardResponse> dashboard(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long environmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.success(executionQueryService.getExecutionDashboard(projectId, environmentId, from, to));
    }
}
