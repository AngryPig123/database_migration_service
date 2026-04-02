package com.dms.api.environment;

import com.dms.common.api.ApiResponse;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.project.dto.DbConnectionTestRequest;
import com.dms.domain.project.dto.DbConnectionTestResponse;
import com.dms.domain.project.dto.DbEnvironmentCreateRequest;
import com.dms.domain.project.dto.DbEnvironmentResponse;
import com.dms.domain.project.dto.DbEnvironmentUpdateRequest;
import com.dms.domain.project.mapper.ProjectMapper;
import com.dms.domain.project.service.DbEnvironmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DbEnvironmentApiController {

    private final DbEnvironmentService dbEnvironmentService;
    private final ProjectMapper projectMapper;
    private final AccessControlService accessControlService;

    public DbEnvironmentApiController(DbEnvironmentService dbEnvironmentService,
                                      ProjectMapper projectMapper,
                                      AccessControlService accessControlService) {
        this.dbEnvironmentService = dbEnvironmentService;
        this.projectMapper = projectMapper;
        this.accessControlService = accessControlService;
    }

    @PostMapping("/projects/{projectId}/environments")
    public ApiResponse<DbEnvironmentResponse> create(@PathVariable Long projectId,
                                                     @Valid @RequestBody DbEnvironmentCreateRequest request) {
        accessControlService.checkProjectWrite(projectId);
        return ApiResponse.success(projectMapper.toEnvironmentResponse(dbEnvironmentService.create(projectId, request)));
    }

    @GetMapping("/projects/{projectId}/environments")
    public ApiResponse<List<DbEnvironmentResponse>> findByProject(@PathVariable Long projectId) {
        accessControlService.checkProjectRead(projectId);
        return ApiResponse.success(dbEnvironmentService.findByProject(projectId).stream()
                .map(projectMapper::toEnvironmentResponse)
                .toList());
    }

    @GetMapping("/environments/{environmentId}")
    public ApiResponse<DbEnvironmentResponse> findOne(@PathVariable Long environmentId) {
        accessControlService.checkEnvironmentRead(environmentId);
        return ApiResponse.success(projectMapper.toEnvironmentResponse(dbEnvironmentService.findActive(environmentId)));
    }

    @PutMapping("/environments/{environmentId}")
    public ApiResponse<DbEnvironmentResponse> update(@PathVariable Long environmentId,
                                                     @Valid @RequestBody DbEnvironmentUpdateRequest request) {
        accessControlService.checkEnvironmentWrite(environmentId);
        return ApiResponse.success(projectMapper.toEnvironmentResponse(dbEnvironmentService.update(environmentId, request)));
    }

    @DeleteMapping("/environments/{environmentId}")
    public ApiResponse<DbEnvironmentResponse> delete(@PathVariable Long environmentId) {
        accessControlService.checkEnvironmentWrite(environmentId);
        return ApiResponse.success(projectMapper.toEnvironmentResponse(dbEnvironmentService.delete(environmentId)));
    }

    @PostMapping("/environments/{environmentId}/connection-test")
    public ApiResponse<DbConnectionTestResponse> connectionTest(@PathVariable Long environmentId) {
        accessControlService.checkEnvironmentWrite(environmentId);
        return ApiResponse.success(dbEnvironmentService.connectionTest(environmentId));
    }

    @PostMapping("/environments/connection-test")
    public ApiResponse<DbConnectionTestResponse> connectionTest(@Valid @RequestBody DbConnectionTestRequest request) {
        return ApiResponse.success(dbEnvironmentService.connectionTest(request));
    }

}
