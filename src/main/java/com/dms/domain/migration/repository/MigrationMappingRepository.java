package com.dms.domain.migration.repository;

import com.dms.domain.migration.entity.MigrationMapping;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MigrationMappingRepository extends JpaRepository<MigrationMapping, Long> {

    Optional<MigrationMapping> findByChangeRequestId(Long changeRequestId);
}
