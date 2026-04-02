package com.dms.api.permission;

import com.dms.common.api.ApiResponse;
import com.dms.domain.access.dto.PermissionDuplicateCheckResponse;
import com.dms.domain.access.dto.PermissionRequest;
import com.dms.domain.access.dto.PermissionResponse;
import com.dms.domain.access.entity.PermissionLevel;
import com.dms.domain.access.mapper.PermissionMapper;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.access.service.PermissionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/permissions")
public class PermissionApiController {

    private final PermissionService permissionService;
    private final PermissionMapper permissionMapper;
    private final AccessControlService accessControlService;

    public PermissionApiController(PermissionService permissionService,
                                   PermissionMapper permissionMapper,
                                   AccessControlService accessControlService) {
        this.permissionService = permissionService;
        this.permissionMapper = permissionMapper;
        this.accessControlService = accessControlService;
    }

    @GetMapping
    public ApiResponse<List<PermissionResponse>> findByUser(@PathVariable Long userId) {
        accessControlService.checkPermissionAdmin();
        return ApiResponse.success(permissionService.findByUser(userId).stream()
                .map(permissionMapper::toResponse)
                .toList());
    }

    @GetMapping("/check-duplicate")
    public ApiResponse<PermissionDuplicateCheckResponse> checkDuplicate(@PathVariable Long userId,
                                                                        @RequestParam Long projectId,
                                                                        @RequestParam(required = false) Long environmentId,
                                                                        @RequestParam PermissionLevel permissionLevel) {
        accessControlService.checkPermissionAdmin();
        return ApiResponse.success(permissionService.checkDuplicate(
                userId,
                new PermissionRequest(projectId, environmentId, permissionLevel)
        ));
    }

    @PostMapping
    public ApiResponse<PermissionResponse> create(@PathVariable Long userId,
                                                  @Valid @RequestBody PermissionRequest request) {
        accessControlService.checkPermissionAdmin();
        return ApiResponse.success(permissionMapper.toResponse(permissionService.create(userId, request)));
    }

    @PutMapping("/{permissionId}")
    public ApiResponse<PermissionResponse> update(@PathVariable Long permissionId,
                                                  @Valid @RequestBody PermissionRequest request) {
        accessControlService.checkPermissionAdmin();
        return ApiResponse.success(permissionMapper.toResponse(permissionService.update(permissionId, request)));
    }

    @DeleteMapping("/{permissionId}")
    public ApiResponse<PermissionResponse> delete(@PathVariable Long permissionId) {
        accessControlService.checkPermissionAdmin();
        return ApiResponse.success(permissionMapper.toResponse(permissionService.delete(permissionId)));
    }
}
