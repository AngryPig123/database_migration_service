package com.dms.api.project;

import com.dms.common.api.ApiResponse;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.project.dto.ProjectCreateRequest;
import com.dms.domain.project.dto.ProjectResponse;
import com.dms.domain.project.dto.ProjectUpdateRequest;
import com.dms.domain.project.mapper.ProjectMapper;
import com.dms.domain.project.service.ProjectApiService;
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
@RequestMapping("/api/projects")
public class ProjectApiController {

    private final ProjectApiService projectApiService;
    private final ProjectMapper projectMapper;
    private final AccessControlService accessControlService;

    public ProjectApiController(ProjectApiService projectApiService,
                                ProjectMapper projectMapper,
                                AccessControlService accessControlService) {
        this.projectApiService = projectApiService;
        this.projectMapper = projectMapper;
        this.accessControlService = accessControlService;
    }

    @PostMapping
    public ApiResponse<ProjectResponse> create(@Valid @RequestBody ProjectCreateRequest request) {
        accessControlService.checkPermissionAdmin();
        return ApiResponse.success(projectMapper.toProjectResponse(projectApiService.create(request)));
    }

    @GetMapping
    public ApiResponse<List<ProjectResponse>> findAll() {
        List<ProjectResponse> projects = accessControlService.isAdmin()
                ? projectApiService.findAllActive().stream().map(projectMapper::toProjectResponse).toList()
                : projectApiService.findAllActive(accessControlService.readableProjectIds()).stream()
                .map(projectMapper::toProjectResponse)
                .toList();
        return ApiResponse.success(projects);
    }

    @GetMapping("/{projectId}")
    public ApiResponse<ProjectResponse> findOne(@PathVariable Long projectId) {
        accessControlService.checkProjectRead(projectId);
        return ApiResponse.success(projectMapper.toProjectResponse(projectApiService.findActive(projectId)));
    }

    @PutMapping("/{projectId}")
    public ApiResponse<ProjectResponse> update(@PathVariable Long projectId,
                                               @Valid @RequestBody ProjectUpdateRequest request) {
        accessControlService.checkProjectWrite(projectId);
        return ApiResponse.success(projectMapper.toProjectResponse(projectApiService.update(projectId, request)));
    }

    @DeleteMapping("/{projectId}")
    public ApiResponse<ProjectResponse> delete(@PathVariable Long projectId) {
        accessControlService.checkProjectWrite(projectId);
        return ApiResponse.success(projectMapper.toProjectResponse(projectApiService.delete(projectId)));
    }
}
