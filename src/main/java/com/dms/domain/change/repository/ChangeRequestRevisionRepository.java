package com.dms.domain.change.repository;

import com.dms.domain.change.entity.ChangeRequestRevision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChangeRequestRevisionRepository extends JpaRepository<ChangeRequestRevision, Long> {
}
