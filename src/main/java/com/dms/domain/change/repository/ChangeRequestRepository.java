package com.dms.domain.change.repository;

import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeRequestStatus;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChangeRequestRepository extends JpaRepository<ChangeRequest, Long> {

    @EntityGraph(attributePaths = {"project", "environment", "requester"})
    List<ChangeRequest> findTop10ByOrderByUpdatedAtDesc();

    @EntityGraph(attributePaths = {"project", "environment", "requester"})
    List<ChangeRequest> findByUseYnOrderByUpdatedAtDesc(String useYn);

    @EntityGraph(attributePaths = {"project", "environment", "requester"})
    Optional<ChangeRequest> findByIdAndUseYn(Long id, String useYn);

    @EntityGraph(attributePaths = {"project", "environment", "requester"})
    List<ChangeRequest> findByStatusInAndUseYnOrderByUpdatedAtDesc(List<ChangeRequestStatus> statuses, String useYn);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select c
            from ChangeRequest c
            join fetch c.project
            join fetch c.environment
            join fetch c.requester
            where c.id = :id
              and c.useYn = 'Y'
            """)
    Optional<ChangeRequest> findForUpdate(@Param("id") Long id);

    long countByProjectIdAndUseYn(Long projectId, String useYn);

    @Query("""
            select function('date', c.createdAt), count(c)
            from ChangeRequest c
            where c.useYn = 'Y'
              and c.createdAt between :from and :to
              and (:projectId is null or c.project.id = :projectId)
            group by function('date', c.createdAt)
            order by function('date', c.createdAt)
            """)
    List<Object[]> aggregateCreatedTrend(@Param("from") java.time.Instant from,
                                         @Param("to") java.time.Instant to,
                                         @Param("projectId") Long projectId);

    @Query("""
            select function('date', c.requestedAt), c.status, count(c)
            from ChangeRequest c
            where c.useYn = 'Y'
              and c.requestedAt is not null
              and c.requestedAt between :from and :to
              and (:projectId is null or c.project.id = :projectId)
            group by function('date', c.requestedAt), c.status
            order by function('date', c.requestedAt)
            """)
    List<Object[]> aggregateStatusTrend(@Param("from") java.time.Instant from,
                                        @Param("to") java.time.Instant to,
                                        @Param("projectId") Long projectId);
}
