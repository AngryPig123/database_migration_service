package com.dms.api.change;

import com.dms.common.api.ApiResponse;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.dto.ChangeRequestCreateRequest;
import com.dms.domain.change.dto.ChangeRequestResponse;
import com.dms.domain.change.dto.ChangeRequestValidationSuccessResponse;
import com.dms.domain.change.mapper.ChangeRequestMapper;
import com.dms.domain.change.service.ChangeRequestCommandService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/change-requests")
public class ChangeRequestApiController {

    private final ChangeRequestCommandService changeRequestCommandService;
    private final ChangeRequestMapper changeRequestMapper;
    private final AccessControlService accessControlService;

    public ChangeRequestApiController(ChangeRequestCommandService changeRequestCommandService,
                                      ChangeRequestMapper changeRequestMapper,
                                      AccessControlService accessControlService) {
        this.changeRequestCommandService = changeRequestCommandService;
        this.changeRequestMapper = changeRequestMapper;
        this.accessControlService = accessControlService;
    }

    @PostMapping("/validate")
    public ApiResponse<ChangeRequestValidationSuccessResponse> validate(
            @Valid @RequestBody ChangeRequestCreateRequest request) {
        accessControlService.checkProjectWrite(request.projectId());
        accessControlService.checkEnvironmentWrite(request.environmentId());
        changeRequestCommandService.validate(request);
        return ApiResponse.success(new ChangeRequestValidationSuccessResponse(true));
    }

    @PostMapping
    public ApiResponse<ChangeRequestResponse> create(@Valid @RequestBody ChangeRequestCreateRequest request) {
        accessControlService.checkProjectWrite(request.projectId());
        accessControlService.checkEnvironmentWrite(request.environmentId());
        return ApiResponse.success(changeRequestMapper.toResponse(
                changeRequestCommandService.create(accessControlService.currentUsername(), request)
        ));
    }
}
