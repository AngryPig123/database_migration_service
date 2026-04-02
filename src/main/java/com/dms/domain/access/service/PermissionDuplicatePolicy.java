package com.dms.domain.access.service;

import com.dms.common.api.FieldValidationError;
import com.dms.common.error.RequestValidationException;
import com.dms.domain.access.dto.PermissionRequest;
import com.dms.domain.access.repository.PermissionRepository;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PermissionDuplicatePolicy {

    private final PermissionRepository permissionRepository;

    public PermissionDuplicatePolicy(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    public void validateCreate(Long userId, PermissionRequest request) {
        if (isDuplicate(userId, request, null)) {
            throw duplicateException(request);
        }
    }

    public void validateUpdate(Long userId, Long permissionId, PermissionRequest request) {
        if (isDuplicate(userId, request, permissionId)) {
            throw duplicateException(request);
        }
    }

    public boolean isDuplicate(Long userId, PermissionRequest request, Long excludePermissionId) {
        if (request.environmentId() == null) {
            if (excludePermissionId == null) {
                return permissionRepository.existsByUserIdAndProjectIdAndEnvironmentIsNullAndPermissionLevelAndUseYn(
                        userId, request.projectId(), request.permissionLevel(), "Y");
            }
            return permissionRepository.existsByUserIdAndProjectIdAndEnvironmentIsNullAndPermissionLevelAndUseYnAndIdNot(
                    userId, request.projectId(), request.permissionLevel(), "Y", excludePermissionId);
        }
        if (excludePermissionId == null) {
            return permissionRepository.existsByUserIdAndProjectIdAndEnvironmentIdAndPermissionLevelAndUseYn(
                    userId, request.projectId(), request.environmentId(), request.permissionLevel(), "Y");
        }
        return permissionRepository.existsByUserIdAndProjectIdAndEnvironmentIdAndPermissionLevelAndUseYnAndIdNot(
                userId, request.projectId(), request.environmentId(), request.permissionLevel(), "Y", excludePermissionId);
    }

    private RequestValidationException duplicateException(PermissionRequest request) {
        String message = request.environmentId() == null
                ? "동일 사용자에게 동일 프로젝트 권한이 이미 등록되어 있습니다. 기존 권한을 수정하거나 삭제 후 다시 시도해 주세요."
                : "동일 사용자에게 동일 DB Environment 권한이 이미 등록되어 있습니다. 기존 권한을 수정하거나 삭제 후 다시 시도해 주세요.";
        return new RequestValidationException(
                "DUPLICATE_PERMISSION",
                message,
                List.of(
                        new FieldValidationError("projectId", request.projectId(), message, "Duplicate"),
                        new FieldValidationError("environmentId", request.environmentId(), message, "Duplicate"),
                        new FieldValidationError(
                                "permissionLevel",
                                request.permissionLevel() != null ? request.permissionLevel().name() : null,
                                message,
                                "Duplicate"
                        )
                )
        );
    }
}
