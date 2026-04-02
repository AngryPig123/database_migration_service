package com.dms.domain.project.mapper;

import com.dms.domain.project.dto.DbEnvironmentResponse;
import com.dms.domain.project.dto.ProjectResponse;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponse toProjectResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getCode(),
                project.getName(),
                project.getDescription(),
                project.getUseYn()
        );
    }

    public DbEnvironmentResponse toEnvironmentResponse(ProjectEnvironment environment) {
        return new DbEnvironmentResponse(
                environment.getId(),
                environment.getProject().getId(),
                environment.getCode(),
                environment.getName(),
                environment.getDbType(),
                environment.getHost(),
                environment.getPort(),
                environment.getDbName(),
                environment.getUsername(),
                environment.getDescription(),
                environment.getUseYn()
        );
    }
}
