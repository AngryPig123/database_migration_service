package com.dms.domain.migration.repository;

import com.dms.domain.migration.entity.MigrationMapping;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MigrationMappingRepository extends JpaRepository<MigrationMapping, Long> {

    @EntityGraph(attributePaths = {"changeRequest", "project", "environment"})
    Optional<MigrationMapping> findByChangeRequest_Id(Long changeRequestId);

    @EntityGraph(attributePaths = {"changeRequest", "project", "environment"})
    List<MigrationMapping> findAllByOrderByCreatedAtDesc();

    @Override
    @EntityGraph(attributePaths = {"changeRequest", "project", "environment"})
    Optional<MigrationMapping> findById(Long id);
}
