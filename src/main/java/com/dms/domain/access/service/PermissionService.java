package com.dms.domain.access.service;

import com.dms.common.error.ResourceNotFoundException;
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

    public PermissionService(PermissionRepository permissionRepository,
                             UserRepository userRepository,
                             ProjectRepository projectRepository,
                             ProjectEnvironmentRepository environmentRepository) {
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
    }

    public List<Permission> findByUser(Long userId) {
        return permissionRepository.findByUserIdAndUseYnOrderByCreatedAtDesc(userId, "Y");
    }

    @Transactional
    public Permission create(Long userId, PermissionRequest request) {
        User user = userRepository.findByIdAndUseYn(userId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다."));
        Project project = projectRepository.findById(request.projectId())
                .filter(Project::isUseYn)
                .orElseThrow(() -> new ResourceNotFoundException("프로젝트를 찾을 수 없습니다."));
        ProjectEnvironment environment = request.environmentId() == null ? null :
                environmentRepository.findByIdAndUseYn(request.environmentId(), "Y")
                        .orElseThrow(() -> new ResourceNotFoundException("DB 환경을 찾을 수 없습니다."));
        if (environment != null && !environment.getProject().getId().equals(project.getId())) {
            throw new IllegalArgumentException("환경과 프로젝트가 일치하지 않습니다.");
        }
        return permissionRepository.save(new Permission(user, project, environment, request.permissionLevel()));
    }

    @Transactional
    public Permission update(Long permissionId, PermissionRequest request) {
        Permission permission = permissionRepository.findByIdAndUseYn(permissionId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("권한을 찾을 수 없습니다."));
        Project project = projectRepository.findById(request.projectId())
                .filter(Project::isUseYn)
                .orElseThrow(() -> new ResourceNotFoundException("프로젝트를 찾을 수 없습니다."));
        ProjectEnvironment environment = request.environmentId() == null ? null :
                environmentRepository.findByIdAndUseYn(request.environmentId(), "Y")
                        .orElseThrow(() -> new ResourceNotFoundException("DB 환경을 찾을 수 없습니다."));
        permission.update(project, environment, request.permissionLevel());
        return permission;
    }

    @Transactional
    public Permission delete(Long permissionId) {
        Permission permission = permissionRepository.findByIdAndUseYn(permissionId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("권한을 찾을 수 없습니다."));
        permission.markDeleted();
        return permission;
    }
}
