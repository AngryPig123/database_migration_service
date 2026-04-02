package com.dms.domain.execution.repository;

import com.dms.domain.execution.entity.ExecutionHistory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExecutionHistoryRepository extends JpaRepository<ExecutionHistory, Long> {

    @EntityGraph(attributePaths = {"environment"})
    List<ExecutionHistory> findTop20ByUseYnOrderByCreatedAtDesc(String useYn);

    @Query("""
            select function('date', e.executedAt), e.executionStatus, count(e)
            from ExecutionHistory e
            where e.useYn = 'Y'
              and e.executedAt is not null
              and e.executedAt between :from and :to
              and (:environmentId is null or e.environment.id = :environmentId)
            group by function('date', e.executedAt), e.executionStatus
            order by function('date', e.executedAt)
            """)
    List<Object[]> aggregateExecutionTrend(@Param("from") java.time.Instant from,
                                           @Param("to") java.time.Instant to,
                                           @Param("environmentId") Long environmentId);
}
