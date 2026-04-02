package com.dms.domain.project.service;

import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.project.dto.ProjectCreateRequest;
import com.dms.domain.project.dto.ProjectUpdateRequest;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.repository.ProjectRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProjectApiService {

    private final ProjectRepository projectRepository;

    public ProjectApiService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional
    public Project create(ProjectCreateRequest request) {
        return projectRepository.save(new Project(request.projectCode(), request.projectName(), request.description()));
    }

    public List<Project> findAllActive() {
        return projectRepository.findByUseYnOrderByCreatedAtDesc("Y");
    }

    public List<Project> findAllActive(List<Long> projectIds) {
        if (projectIds.isEmpty()) {
            return List.of();
        }
        return projectRepository.findByIdInAndUseYnOrderByCreatedAtDesc(projectIds, "Y");
    }

    public Project findActive(Long projectId) {
        return projectRepository.findByIdAndUseYn(projectId, "Y")
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
    }

    @Transactional
    public Project update(Long projectId, ProjectUpdateRequest request) {
        Project project = findActive(projectId);
        project.update(request.projectName(), request.description());
        return project;
    }

    @Transactional
    public Project delete(Long projectId) {
        Project project = findActive(projectId);
        project.markDeleted();
        return project;
    }
}
