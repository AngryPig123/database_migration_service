package com.dms.domain.execution.repository;

import com.dms.domain.execution.entity.ExecutionHistory;
import com.dms.domain.execution.entity.ExecutionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExecutionHistoryRepository extends JpaRepository<ExecutionHistory, Long> {

    @EntityGraph(attributePaths = {"environment"})
    List<ExecutionHistory> findTop20ByUseYnOrderByCreatedAtDesc(String useYn);

    @EntityGraph(attributePaths = {"environment", "environment.project", "migrationMapping", "migrationMapping.changeRequest"})
    @Query("""
            select e
            from ExecutionHistory e
            join e.environment env
            join e.migrationMapping mm
            join mm.changeRequest cr
            where e.useYn = 'Y'
              and (:projectId is null or env.project.id = :projectId)
              and (:environmentId is null or env.id = :environmentId)
              and (:status is null or e.executionStatus = :status)
              and (:from is null or e.executedAt >= :from)
              and (:to is null or e.executedAt <= :to)
            order by e.executedAt desc, e.id desc
            """)
    List<ExecutionHistory> search(@Param("projectId") Long projectId,
                                  @Param("environmentId") Long environmentId,
                                  @Param("status") ExecutionStatus status,
                                  @Param("from") Instant from,
                                  @Param("to") Instant to);

    @EntityGraph(attributePaths = {"environment", "environment.project", "migrationMapping", "migrationMapping.changeRequest"})
    Optional<ExecutionHistory> findTopByMigrationMapping_IdOrderByExecutedAtDesc(Long migrationMappingId);

    @Query("""
            select function('date', e.executedAt), e.executionStatus, count(e)
            from ExecutionHistory e
            where e.useYn = 'Y'
              and e.executedAt is not null
              and e.executedAt between :from and :to
              and (:projectId is null or e.environment.project.id = :projectId)
              and (:environmentId is null or e.environment.id = :environmentId)
            group by function('date', e.executedAt), e.executionStatus
            order by function('date', e.executedAt)
            """)
    List<Object[]> aggregateExecutionTrend(@Param("from") java.time.Instant from,
                                           @Param("to") java.time.Instant to,
                                           @Param("projectId") Long projectId,
                                           @Param("environmentId") Long environmentId);
}
