package com.dms.domain.project.repository;

import com.dms.domain.project.entity.ProjectEnvironment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectEnvironmentRepository extends JpaRepository<ProjectEnvironment, Long> {

    @EntityGraph(attributePaths = "project")
    List<ProjectEnvironment> findByProjectIdAndUseYnOrderBySequenceNoAsc(Long projectId, String useYn);

    @EntityGraph(attributePaths = "project")
    List<ProjectEnvironment> findByUseYnOrderBySequenceNoAsc(String useYn);

    @EntityGraph(attributePaths = "project")
    List<ProjectEnvironment> findByProjectIdInAndUseYnOrderBySequenceNoAsc(List<Long> projectIds, String useYn);

    @EntityGraph(attributePaths = "project")
    Optional<ProjectEnvironment> findByIdAndUseYn(Long environmentId, String useYn);

    boolean existsByDbTypeAndHostAndPortAndDbName(String dbType, String host, Integer port, String dbName);

    boolean existsByDbTypeAndHostAndPortAndDbNameAndIdNot(String dbType, String host, Integer port, String dbName, Long id);
}
