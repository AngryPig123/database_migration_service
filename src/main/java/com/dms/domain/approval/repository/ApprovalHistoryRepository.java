package com.dms.domain.approval.repository;

import com.dms.domain.approval.entity.ApprovalHistory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {

    @EntityGraph(attributePaths = {"actor"})
    List<ApprovalHistory> findByChangeRequestIdOrderByActedAtAsc(Long changeRequestId);
}
