package com.dms.domain.project.service;

import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.repository.ProjectEnvironmentRepository;
import com.dms.domain.project.repository.ProjectRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProjectQueryService {

    private final ProjectRepository projectRepository;
    private final ProjectEnvironmentRepository environmentRepository;

    public ProjectQueryService(ProjectRepository projectRepository,
                               ProjectEnvironmentRepository environmentRepository) {
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
    }

    public List<Project> findAll() {
        return projectRepository.findByUseYnOrderByCreatedAtDesc("Y");
    }

    public List<Project> findAllByIds(List<Long> projectIds) {
        if (projectIds.isEmpty()) {
            return List.of();
        }
        return projectRepository.findByIdInAndUseYnOrderByCreatedAtDesc(projectIds, "Y");
    }

    public Project findProject(Long projectId) {
        return projectRepository.findByIdAndUseYn(projectId, "Y").orElseThrow();
    }

    public List<ProjectEnvironment> findEnvironments(Long projectId) {
        return environmentRepository.findByProjectIdAndUseYnOrderBySequenceNoAsc(projectId, "Y");
    }

    public ProjectEnvironment findEnvironment(Long environmentId) {
        return environmentRepository.findByIdAndUseYn(environmentId, "Y").orElseThrow();
    }

    public List<ProjectEnvironment> findAllEnvironments() {
        return environmentRepository.findByUseYnOrderBySequenceNoAsc("Y");
    }

    public List<ProjectEnvironment> findAllEnvironmentsByProjectIds(List<Long> projectIds) {
        if (projectIds.isEmpty()) {
            return List.of();
        }
        return environmentRepository.findByProjectIdInAndUseYnOrderBySequenceNoAsc(projectIds, "Y");
    }
}
