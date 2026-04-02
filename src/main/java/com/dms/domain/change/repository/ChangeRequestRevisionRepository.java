package com.dms.domain.change.repository;

import com.dms.domain.change.entity.ChangeRequestRevision;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChangeRequestRevisionRepository extends JpaRepository<ChangeRequestRevision, Long> {

    Optional<ChangeRequestRevision> findTopByChangeRequestIdOrderByRevisionNoDesc(Long changeRequestId);
}
