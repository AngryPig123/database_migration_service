package com.dms.domain.project.repository;

import com.dms.domain.project.entity.Project;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByUseYnOrderByCreatedAtDesc(String useYn);

    List<Project> findByIdInAndUseYnOrderByCreatedAtDesc(List<Long> projectIds, String useYn);

    Optional<Project> findByIdAndUseYn(Long id, String useYn);

    @Query("""
            select function('date', p.createdAt), count(p)
            from Project p
            where p.useYn = 'Y'
              and p.createdAt between :from and :to
              and (:projectId is null or p.id = :projectId)
            group by function('date', p.createdAt)
            order by function('date', p.createdAt)
            """)
    List<Object[]> aggregateProjectTrend(@Param("from") Instant from,
                                         @Param("to") Instant to,
                                         @Param("projectId") Long projectId);
}
