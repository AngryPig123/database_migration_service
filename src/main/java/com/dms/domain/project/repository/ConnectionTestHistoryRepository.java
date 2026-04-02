package com.dms.domain.project.repository;

import com.dms.domain.project.entity.ConnectionTestHistory;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConnectionTestHistoryRepository extends JpaRepository<ConnectionTestHistory, Long> {

    @Query("""
            select function('date', c.testedAt), c.success, count(c)
            from ConnectionTestHistory c
            where c.useYn = 'Y'
              and c.testedAt between :from and :to
              and (:environmentId is null or c.environment.id = :environmentId)
            group by function('date', c.testedAt), c.success
            order by function('date', c.testedAt)
            """)
    List<Object[]> aggregateEnvironmentTrend(@Param("from") Instant from,
                                             @Param("to") Instant to,
                                             @Param("environmentId") Long environmentId);
}
