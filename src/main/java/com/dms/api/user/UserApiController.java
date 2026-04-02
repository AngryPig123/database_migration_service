package com.dms.api.user;

import com.dms.common.api.ApiResponse;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.user.dto.UserResponse;
import com.dms.domain.user.mapper.UserMapper;
import com.dms.domain.user.service.UserApiService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserApiService userApiService;
    private final UserMapper userMapper;
    private final AccessControlService accessControlService;

    public UserApiController(UserApiService userApiService,
                             UserMapper userMapper,
                             AccessControlService accessControlService) {
        this.userApiService = userApiService;
        this.userMapper = userMapper;
        this.accessControlService = accessControlService;
    }

    @GetMapping
    public ApiResponse<List<UserResponse>> findAll() {
        accessControlService.checkPermissionAdmin();
        return ApiResponse.success(userApiService.findAllActive().stream()
                .map(userMapper::toResponse)
                .toList());
    }
}
