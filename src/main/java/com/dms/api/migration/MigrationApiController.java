package com.dms.api.migration;

import com.dms.common.api.ApiResponse;
import com.dms.domain.migration.dto.MigrationExecuteResponse;
import com.dms.domain.migration.dto.MigrationExecutionStatusResponse;
import com.dms.domain.migration.service.MigrationExecutionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/migrations")
public class MigrationApiController {

    private final MigrationExecutionService migrationExecutionService;

    public MigrationApiController(MigrationExecutionService migrationExecutionService) {
        this.migrationExecutionService = migrationExecutionService;
    }

    @PostMapping("/change-requests/{changeRequestId}/execute")
    public ApiResponse<MigrationExecuteResponse> execute(@PathVariable Long changeRequestId) {
        return ApiResponse.success(migrationExecutionService.execute(changeRequestId));
    }

    @GetMapping("/change-requests/{changeRequestId}/status")
    public ApiResponse<MigrationExecutionStatusResponse> status(@PathVariable Long changeRequestId) {
        return ApiResponse.success(migrationExecutionService.getStatus(changeRequestId));
    }
}
