package com.dms.domain.access.service;

import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.access.dto.PermissionDuplicateCheckResponse;
import com.dms.domain.access.dto.PermissionRequest;
import com.dms.domain.access.entity.Permission;
import com.dms.domain.access.repository.PermissionRepository;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.repository.ProjectEnvironmentRepository;
import com.dms.domain.project.repository.ProjectRepository;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectEnvironmentRepository environmentRepository;
    private final PermissionDuplicatePolicy permissionDuplicatePolicy;

    public PermissionService(PermissionRepository permissionRepository,
                             UserRepository userRepository,
                             ProjectRepository projectRepository,
                             ProjectEnvironmentRepository environmentRepository,
                             PermissionDuplicatePolicy permissionDuplicatePolicy) {
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
        this.permissionDuplicatePolicy = permissionDuplicatePolicy;
    }

    public List<Permission> findByUser(Long userId) {
        return permissionRepository.findByUserIdAndUseYnOrderByCreatedAtDesc(userId, "Y");
    }

    @Transactional
    public Permission create(Long userId, PermissionRequest request) {
        User user = userRepository.findByIdAndUseYn(userId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Project project = projectRepository.findById(request.projectId())
                .filter(Project::isUseYn)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        ProjectEnvironment environment = resolveEnvironment(project, request.environmentId());

        permissionDuplicatePolicy.validateCreate(userId, request);
        return permissionRepository.save(new Permission(user, project, environment, request.permissionLevel()));
    }

    @Transactional
    public Permission update(Long permissionId, PermissionRequest request) {
        Permission permission = permissionRepository.findByIdAndUseYn(permissionId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found."));
        Project project = projectRepository.findById(request.projectId())
                .filter(Project::isUseYn)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        ProjectEnvironment environment = resolveEnvironment(project, request.environmentId());

        permissionDuplicatePolicy.validateUpdate(permission.getUser().getId(), permissionId, request);
        permission.update(project, environment, request.permissionLevel());
        return permission;
    }

    @Transactional
    public Permission delete(Long permissionId) {
        Permission permission = permissionRepository.findByIdAndUseYn(permissionId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found."));
        permission.markDeleted();
        return permission;
    }

    public PermissionDuplicateCheckResponse checkDuplicate(Long userId, PermissionRequest request) {
        boolean duplicate = permissionDuplicatePolicy.isDuplicate(userId, request, null);
        String message = duplicate
                ? (request.environmentId() == null
                ? "동일 프로젝트 권한이 이미 존재합니다."
                : "동일 DB Environment 권한이 이미 존재합니다.")
                : "사용 가능한 권한 조합입니다.";
        return new PermissionDuplicateCheckResponse(duplicate, message);
    }

    private ProjectEnvironment resolveEnvironment(Project project, Long environmentId) {
        if (environmentId == null) {
            return null;
        }
        ProjectEnvironment environment = environmentRepository.findByIdAndUseYn(environmentId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("DB environment not found."));
        if (!environment.getProject().getId().equals(project.getId())) {
            throw new IllegalArgumentException("Environment and project do not match.");
        }
        return environment;
    }
}
